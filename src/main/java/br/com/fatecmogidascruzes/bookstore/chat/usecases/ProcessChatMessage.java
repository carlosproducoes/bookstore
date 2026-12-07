package br.com.fatecmogidascruzes.bookstore.chat.usecases;

import br.com.fatecmogidascruzes.bookstore.catalog.entities.Book;
import br.com.fatecmogidascruzes.bookstore.catalog.entities.Category;
import br.com.fatecmogidascruzes.bookstore.catalog.repositories.BookRepository;
import br.com.fatecmogidascruzes.bookstore.chat.entities.ChatMessage;
import br.com.fatecmogidascruzes.bookstore.chat.entities.ChatSession;
import br.com.fatecmogidascruzes.bookstore.chat.repositories.ChatMessageRepository;
import br.com.fatecmogidascruzes.bookstore.chat.repositories.ChatSessionRepository;
import br.com.fatecmogidascruzes.bookstore.customer.entities.Customer;
import br.com.fatecmogidascruzes.bookstore.customer.repositories.CustomerRepository;
import br.com.fatecmogidascruzes.bookstore.order.entities.Order;
import br.com.fatecmogidascruzes.bookstore.order.repositories.OrderRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.text.Normalizer;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
public class ProcessChatMessage {

    private final CustomerRepository customerRepository;
    private final BookRepository bookRepository;
    private final OrderRepository orderRepository;
    private final ChatSessionRepository chatSessionRepository;
    private final ChatMessageRepository chatMessageRepository;
    private final TrainRecommendationModel trainRecommendationModel;
    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(4))
            .build();

    @Value("${ai.ollama.url:http://host.docker.internal:11434/api/chat}")
    private String ollamaApiUrl;

    @Value("${ai.ollama.model:bookstation-v1}")
    private String ollamaModelName;

    @Value("${ai.ollama.timeout-seconds:15}")
    private int ollamaTimeoutSeconds;

    @Value("${ai.gemini.api-key:}")
    private String geminiApiKey;

    @Value("${ai.gemini.base-url:https://generativelanguage.googleapis.com/v1beta/models}")
    private String geminiBaseUrl;

    @Value("${ai.gemini.model:gemini-2.5-flash}")
    private String geminiModelName;

    @Value("${ai.gemini.timeout-seconds:12}")
    private int geminiTimeoutSeconds;

    @Value("${ai.temperature:0.2}")
    private double aiTemperature;

    @Value("${ai.top-p:0.9}")
    private double aiTopP;

    @Value("${ai.session-memory-limit:8}")
    private int sessionMemoryLimit;

    @Value("${ai.max-book-cards:3}")
    private int maxBookCards;

    @Value("${ai.context-catalog-size:8}")
    private int contextCatalogSize;

    @Value("${ai.max-response-tokens:350}")
    private int maxResponseTokens;

    // Palavras da pergunta que não ajudam a achar um livro (já sem acento e em minúsculas).
    private static final Set<String> PALAVRAS_COMUNS = Set.of(
            "livro", "livros", "catalogo", "loja", "livraria", "voce", "voces", "para", "como", "qual", "quais",
            "sobre", "tema", "assunto", "quero", "queria", "gostaria", "procuro", "procurando", "estou", "tenho",
            "tem", "temos", "algum", "alguma", "alguns", "esse", "essa", "este", "esta", "isso", "dele", "dela",
            "meu", "minha", "meus", "minhas", "mim", "com", "sem", "por", "que", "uma", "uns", "umas", "dos", "das",
            "nos", "nas", "mais", "muito", "bom", "boa", "melhor", "hoje", "agora", "momento", "neste", "nesse",
            "recomenda", "recomende", "recomendacao", "recomendar", "indica", "indique", "sugere", "sugira",
            "personalizado", "personalizada", "base", "perfil", "historico", "compras", "compra", "comprei",
            "preferencias", "preferencia", "gosto", "gostei", "ler", "leitura", "disponivel", "disponiveis",
            "primeiro", "segundo", "ultimo", "quantas", "quantos", "paginas", "sinopse", "autor", "preco",
            "quem", "quando", "onde", "ola", "obrigado", "obrigada", "favor", "pode", "poderia", "leis", "outro", "outra"
    );

    public ProcessChatMessage(
            CustomerRepository customerRepository,
            BookRepository bookRepository,
            OrderRepository orderRepository,
            ChatSessionRepository chatSessionRepository,
            ChatMessageRepository chatMessageRepository,
            TrainRecommendationModel trainRecommendationModel
    ) {
        this.customerRepository = customerRepository;
        this.bookRepository = bookRepository;
        this.orderRepository = orderRepository;
        this.chatSessionRepository = chatSessionRepository;
        this.chatMessageRepository = chatMessageRepository;
        this.trainRecommendationModel = trainRecommendationModel;
    }

    public ChatSession getOrCreateActiveSession(Long customerId) {
        return chatSessionRepository.findFirstByCustomerIdAndEndedAtIsNullOrderByIdDesc(customerId)
                .orElseGet(() -> {
                    ChatSession s = new ChatSession();
                    s.setCustomerId(customerId);
                    s.setStartedAt(LocalDateTime.now());
                    return chatSessionRepository.save(s);
                });
    }

    @Transactional
    public ChatSession startNewSession(Long customerId) {
        chatSessionRepository.findFirstByCustomerIdAndEndedAtIsNullOrderByIdDesc(customerId)
                .ifPresent(existing -> {
                    existing.setEndedAt(LocalDateTime.now());
                    chatSessionRepository.save(existing);
                });
        ChatSession fresh = new ChatSession();
        fresh.setCustomerId(customerId);
        fresh.setStartedAt(LocalDateTime.now());
        return chatSessionRepository.save(fresh);
    }

    /**
     * Fluxo estrito de conversa:
     * 1. Busca no MySQL o catálogo/estoque atual, compras ENTREGUE do cliente,
     *    preferências do cliente, feedbacks e as últimas 8 mensagens da conversa.
     * 2. Tenta no Ollama Local (bookstation-v1).
     * 3. Se o Ollama falhar, tenta na API do Google Gemini (gemini-2.5-flash).
     * 4. Se o Gemini falhar (ex: falta de GEMINI_API_KEY), retorna mensagem de erro ao cliente.
     */
    @Transactional
    public Map<String, Object> execute(Long customerId, String userText) {
        Customer customer = customerRepository.findById(customerId)
                .orElseGet(() -> customerRepository.findAll().stream().findFirst().orElseThrow());
        List<Book> activeBooks = bookRepository.findByIsActiveTrue();
        List<Order> allDeliveredOrders = orderRepository.findAllByOrderByIdDesc().stream()
                .filter(o -> "ENTREGUE".equalsIgnoreCase(o.getStatus()))
                .toList();
        List<ChatMessage> allFeedbacks = chatMessageRepository.findByFeedbackIsNotNullOrderByIdAsc();
        Map<Long, Long> sessionToCustomer = chatSessionRepository.findAll().stream()
                .collect(Collectors.toMap(ChatSession::getId, ChatSession::getCustomerId, (a, b) -> a));

        ChatSession session = getOrCreateActiveSession(customer.getId());

        // Busca as últimas N mensagens da conversa ativa em ordem cronológica (parametrizado via AI_SESSION_MEMORY_LIMIT)
        List<ChatMessage> allSessionMessages = chatMessageRepository.findBySessionIdOrderByCreatedAtAscIdAsc(session.getId());
        int fromIdx = Math.max(0, allSessionMessages.size() - sessionMemoryLimit);
        List<ChatMessage> sessionMemory = new ArrayList<>(allSessionMessages.subList(fromIdx, allSessionMessages.size()));

        // Salva a mensagem do usuário
        ChatMessage userMsg = new ChatMessage();
        userMsg.setSessionId(session.getId());
        userMsg.setSender("USER");
        userMsg.setMessage(userText);
        userMsg.setCreatedAt(LocalDateTime.now());
        chatMessageRepository.save(userMsg);

        // Monta o System Prompt estruturado com [REGRAS RÍGIDAS DE GUARDRAIL], [DADOS DO CLIENTE] e [CATÁLOGO ATIVO]
        // O modelo recebe só uma seleção curta do catálogo (parametrizado via AI_CONTEXT_CATALOG_SIZE)
        List<Book> contextBooks = selectContextBooks(
                customer, activeBooks, allDeliveredOrders, allFeedbacks, sessionToCustomer, userText, sessionMemory);
        String systemPrompt = buildRuntimeSystemPrompt(
                customer, activeBooks, contextBooks, allDeliveredOrders, allFeedbacks, sessionToCustomer);

        // 1. Tenta Ollama -> 2. Tenta Gemini -> 3. Retorna erro caso ambos falhem
        // A pergunta vai ao modelo com o resultado da busca no catálogo; no banco fica só o texto do cliente
        String userTextWithSearch = userText + buildCatalogSearchNote(userText, activeBooks);
        EngineGenerationResult generation = callOllamaOrGeminiFallback(systemPrompt, sessionMemory, userTextWithSearch, activeBooks);

        // Salva a resposta no banco
        ChatMessage aiMsg = new ChatMessage();
        aiMsg.setSessionId(session.getId());
        aiMsg.setSender("AI");
        aiMsg.setMessage(generation.text());
        aiMsg.setAiEngine(generation.engineBadge());
        if (!generation.referencedBooks().isEmpty()) {
            String ids = generation.referencedBooks().stream()
                    .map(b -> String.valueOf(b.getId()))
                    .collect(Collectors.joining(","));
            aiMsg.setRecommendedBookIds(ids);
        }
        aiMsg.setCreatedAt(LocalDateTime.now());
        chatMessageRepository.save(aiMsg);

        return formatMessageDTO(aiMsg, activeBooks);
    }

    /**
     * Escolhe os livros que entram no bloco [CATÁLOGO ATIVO] do prompt, nesta ordem:
     * 1. livros que casam com as palavras da pergunta (título, autor, categoria e sinopse);
     * 2. livros já citados na conversa atual, para o cliente poder perguntar sobre eles;
     * 3. candidatos do cliente: sem os rejeitados (👎), com as categorias preferidas e os não comprados na frente.
     * O total é limitado por ai.context-catalog-size.
     */
    private List<Book> selectContextBooks(
            Customer customer,
            List<Book> activeBooks,
            List<Order> allDeliveredOrders,
            List<ChatMessage> allFeedbacks,
            Map<Long, Long> sessionToCustomer,
            String userText,
            List<ChatMessage> sessionMemory
    ) {
        int limit = Math.max(1, contextCatalogSize);
        // Todos os livros com estoque e não rejeitados pelo cliente, já na ordem de preferência
        List<Book> ranked = trainRecommendationModel.selectCandidateBooksForCustomer(
                customer, activeBooks, allDeliveredOrders, allFeedbacks, sessionToCustomer, activeBooks.size());

        Map<Long, Book> selected = new LinkedHashMap<>();

        // 1. Livros que casam com a pergunta (o cliente perguntou por eles, então entram mesmo se rejeitados)
        Set<String> stems = questionStems(userText);
        if (!stems.isEmpty()) {
            Map<Book, Integer> scores = new LinkedHashMap<>();
            for (Book b : activeBooks) {
                if (b.getAvailableStock() <= 0) continue;
                int score = matchScore(b, stems);
                if (score > 0) scores.put(b, score);
            }
            scores.entrySet().stream()
                    .sorted((a, b) -> Integer.compare(b.getValue(), a.getValue()))
                    .limit(Math.max(1, limit / 2))
                    .forEach(e -> selected.put(e.getKey().getId(), e.getKey()));
        }

        // 2. Livros citados na conversa atual (só os não rejeitados)
        StringBuilder memoryText = new StringBuilder();
        for (ChatMessage m : sessionMemory) {
            memoryText.append(m.getMessage()).append(' ');
        }
        String normMemory = normalize(memoryText.toString());
        for (Book b : ranked) {
            if (selected.size() >= limit) break;
            if (normMemory.contains(normalize(b.getTitle()))) {
                selected.putIfAbsent(b.getId(), b);
            }
        }

        // 3. Candidatos do cliente
        for (Book b : ranked) {
            if (selected.size() >= limit) break;
            selected.putIfAbsent(b.getId(), b);
        }
        return new ArrayList<>(selected.values());
    }

    /**
     * Busca no catálogo antes da chamada: quando uma palavra da pergunta aparece no título, no autor ou na
     * categoria de um livro, o nome dele segue junto da pergunta, para o modelo apresentá-lo.
     */
    private String buildCatalogSearchNote(String userText, List<Book> activeBooks) {
        Set<String> stems = questionStems(userText);
        if (stems.isEmpty()) return "";
        List<String> found = new ArrayList<>();
        for (Book b : activeBooks) {
            if (b.getAvailableStock() <= 0 || found.size() >= 2) continue;
            if (matchScore(b, stems) >= 3) {
                found.add("\"" + b.getTitle() + "\" (COD: " + b.getCode() + ")"
                        + (b.getAuthor() != null ? ", de " + b.getAuthor().getName() : ""));
            }
        }
        if (found.isEmpty()) return "";
        // Redação medida no modelo local: outras formas da mesma instrução foram ignoradas por ele
        return found.size() == 1
                ? "\n\n(Sistema: o livro do catálogo que trata desse assunto é " + found.get(0) + ". Apresente-o ao cliente.)"
                : "\n\n(Sistema: os livros do catálogo que tratam desse assunto são " + String.join("; ", found)
                        + ". Apresente-os ao cliente.)";
    }

    private Set<String> questionStems(String userText) {
        Set<String> stems = new LinkedHashSet<>();
        for (String word : normalize(userText).split("[^a-z0-9]+")) {
            if (word.length() < 4 || PALAVRAS_COMUNS.contains(word)) continue;
            stems.add(stem(word));
        }
        return stems;
    }

    // Radical simples: tira o plural e fica com as 5 primeiras letras ("robôs" e "robótica" casam com "robô").
    private String stem(String word) {
        String w = word.endsWith("s") && word.length() > 4 ? word.substring(0, word.length() - 1) : word;
        return w.length() > 5 ? w.substring(0, 5) : w;
    }

    private int matchScore(Book b, Set<String> stems) {
        String strong = normalize(b.getTitle() + " "
                + (b.getAuthor() != null ? b.getAuthor().getName() : "") + " "
                + b.getCategories().stream().map(Category::getName).collect(Collectors.joining(" ")));
        String weak = normalize(b.getSynopsis());
        int score = 0;
        for (String s : stems) {
            if (hasWordStartingWith(strong, s)) score += 3;
            else if (hasWordStartingWith(weak, s)) score += 1;
        }
        return score;
    }

    private boolean hasWordStartingWith(String text, String stem) {
        for (String word : text.split("[^a-z0-9]+")) {
            if (word.startsWith(stem)) return true;
        }
        return false;
    }

    private String buildRuntimeSystemPrompt(
            Customer customer,
            List<Book> activeBooks,
            List<Book> contextBooks,
            List<Order> allDeliveredOrders,
            List<ChatMessage> allFeedbacks,
            Map<Long, Long> sessionToCustomer
    ) {
        Long customerId = customer.getId();
        List<String> deliveredTitles = trainRecommendationModel.getCustomerDeliveredBookTitles(customerId, allDeliveredOrders);
        String prefs = trainRecommendationModel.formatCustomerPreferences(customer);
        String purchases = deliveredTitles.isEmpty() ? "Nenhuma compra entregue (Cliente Novo)" : String.join(", ", deliveredTitles);

        Map<Long, String> bookTitles = activeBooks.stream()
                .collect(Collectors.toMap(Book::getId, Book::getTitle, (a, b) -> a));
        List<String> approvedTitles = new ArrayList<>();
        List<String> rejectedTitles = new ArrayList<>();

        for (ChatMessage m : allFeedbacks) {
            if (customerId.equals(sessionToCustomer.get(m.getSessionId()))
                    && m.getRecommendedBookIds() != null && !m.getRecommendedBookIds().isBlank()) {
                for (String part : m.getRecommendedBookIds().split(",")) {
                    try {
                        Long bId = Long.parseLong(part.trim());
                        String t = bookTitles.get(bId);
                        if (t != null) {
                            if ("UNHELPFUL".equalsIgnoreCase(m.getFeedback()) && !rejectedTitles.contains(t)) {
                                rejectedTitles.add(t);
                            } else if ("HELPFUL".equalsIgnoreCase(m.getFeedback()) && !approvedTitles.contains(t)) {
                                approvedTitles.add(t);
                            }
                        }
                    } catch (NumberFormatException ignored) {
                    }
                }
            }
        }

        StringBuilder catalogBlock = new StringBuilder();
        for (Book b : contextBooks) {
            if (b.getAvailableStock() <= 0) continue;
            String cats = b.getCategories().stream().map(Category::getName).collect(Collectors.joining("/"));
            catalogBlock.append(String.format(Locale.US,
                    "- %s (COD: %s) | %s | %s | R$ %.2f | Estoque: %d un | %d págs | ISBN: %s | Sinopse: %s\n",
                    b.getTitle(), b.getCode(),
                    b.getAuthor() != null ? b.getAuthor().getName() : "Autor",
                    cats, b.getSellingPrice(), b.getAvailableStock(), b.getPages(), b.getIsbn(), b.getSynopsis()
            ));
        }

        StringBuilder prompt = new StringBuilder();
        prompt.append("Você é o Assistente Literário Oficial da Livraria LES (modelo ").append(ollamaModelName).append(").\n\n");
        prompt.append("[REGRAS RÍGIDAS DE GUARDRAIL]\n");
        prompt.append("1. Responda ESTRITAMENTE com base nos dados do bloco [CATÁLOGO ATIVO] e [DADOS DO CLIENTE].\n");
        prompt.append("2. NUNCA invente livros, preços ou estoques ausentes no catálogo.\n");
        prompt.append("3. NUNCA calcule frete no chat (oriente que o frete é calculado no checkout).\n");
        prompt.append("4. Recuse educadamente qualquer assunto fora de livros e leitura.\n\n");
        prompt.append("[DADOS DO CLIENTE]\n");
        prompt.append("- Nome: ").append(customer.getName()).append(" (ID: ").append(customer.getId()).append(")\n");
        prompt.append("- Preferências cadastradas: ").append(prefs).append("\n");
        prompt.append("- Histórico de compras ENTREGUE: ").append(purchases).append("\n");
        if (!approvedTitles.isEmpty() || !rejectedTitles.isEmpty()) {
            prompt.append("- Feedbacks do cliente no chat: ");
            if (!approvedTitles.isEmpty()) {
                prompt.append("Aprovou (👍): ").append(String.join(", ", approvedTitles)).append(" ");
            }
            if (!rejectedTitles.isEmpty()) {
                prompt.append("| Rejeitou (👎 - NÃO recomendar): ").append(String.join(", ", rejectedTitles));
            }
            prompt.append("\n");
        }
        prompt.append("\n[CATÁLOGO ATIVO]\n");
        prompt.append(catalogBlock.toString().trim());
        return prompt.toString();
    }

    private EngineGenerationResult callOllamaOrGeminiFallback(
            String systemPrompt,
            List<ChatMessage> sessionMemory,
            String userText,
            List<Book> activeBooks
    ) {
        // 1. Tenta no Ollama Local (http://host.docker.internal:11434/api/chat, model: bookstation-v1)
        try {
            StringBuilder messagesJson = new StringBuilder("[");
            messagesJson.append("{\"role\":\"system\",\"content\":\"").append(escapeJson(systemPrompt)).append("\"}");
            for (ChatMessage m : sessionMemory) {
                String role = "USER".equalsIgnoreCase(m.getSender()) ? "user" : "assistant";
                messagesJson.append(",{\"role\":\"").append(role).append("\",\"content\":\"")
                        .append(escapeJson(m.getMessage())).append("\"}");
            }
            messagesJson.append(",{\"role\":\"user\",\"content\":\"").append(escapeJson(userText)).append("\"}]");

            String requestBody = String.format(Locale.US,
                    "{\"model\":\"%s\",\"stream\":false,\"options\":{\"temperature\":%.2f,\"top_p\":%.2f,\"num_predict\":%d},\"messages\":%s}",
                    escapeJson(ollamaModelName), aiTemperature, aiTopP, maxResponseTokens, messagesJson
            );

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(ollamaApiUrl))
                    .timeout(Duration.ofSeconds(ollamaTimeoutSeconds))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() == 200) {
                String content = extractJsonField(response.body(), "content").trim();
                if (!content.isBlank()) {
                    List<Book> citedBooks = detectBooksCitedInResponse(content, activeBooks);
                    return new EngineGenerationResult(content, "Ollama Fine-Tuned (" + ollamaModelName + ")", citedBooks);
                }
            }
            System.out.println("[AI-CHAT] Ollama retornou status " + response.statusCode() + ". Tentando Fallback no Gemini...");
        } catch (Exception e) {
            System.out.println("[AI-CHAT] Falha ao conectar no Ollama (" + e.getMessage() + "). Tentando Fallback no Gemini...");
        }

        // 2. Se o Ollama falhar, tenta no Google Gemini (parametrizado via GEMINI_MODEL_NAME / AI_TEMPERATURE / AI_TOP_P)
        if (geminiApiKey != null && !geminiApiKey.isBlank()) {
            try {
                String geminiUrl = geminiBaseUrl + "/"
                        + geminiModelName + ":generateContent?key=" + geminiApiKey;

                StringBuilder contentsJson = new StringBuilder("[");
                for (ChatMessage m : sessionMemory) {
                    String role = "USER".equalsIgnoreCase(m.getSender()) ? "user" : "model";
                    contentsJson.append("{\"role\":\"").append(role).append("\",\"parts\":[{\"text\":\"")
                            .append(escapeJson(m.getMessage())).append("\"}]},");
                }
                contentsJson.append("{\"role\":\"user\",\"parts\":[{\"text\":\"").append(escapeJson(userText)).append("\"}]}]");

                String body = String.format(Locale.US,
                        "{\"system_instruction\":{\"parts\":[{\"text\":\"%s\"}]},\"generationConfig\":{\"temperature\":%.2f,\"topP\":%.2f},\"contents\":%s}",
                        escapeJson(systemPrompt), aiTemperature, aiTopP, contentsJson
                );

                HttpRequest req = HttpRequest.newBuilder()
                        .uri(URI.create(geminiUrl))
                        .timeout(Duration.ofSeconds(geminiTimeoutSeconds))
                        .header("Content-Type", "application/json")
                        .POST(HttpRequest.BodyPublishers.ofString(body))
                        .build();

                HttpResponse<String> resp = httpClient.send(req, HttpResponse.BodyHandlers.ofString());
                if (resp.statusCode() == 200) {
                    String text = extractJsonField(resp.body(), "text").trim();
                    if (!text.isBlank()) {
                        List<Book> citedBooks = detectBooksCitedInResponse(text, activeBooks);
                        return new EngineGenerationResult(text, "Gemini 2.5 Flash (Fallback)", citedBooks);
                    }
                }
                System.out.println("[AI-CHAT] Gemini retornou status " + resp.statusCode() + ".");
            } catch (Exception ex) {
                System.out.println("[AI-CHAT] Falha ao conectar na API do Gemini (" + ex.getMessage() + ").");
            }
        } else {
            System.out.println("[AI-CHAT] GEMINI_API_KEY não configurada para o fallback.");
        }

        // 3. Se o Gemini também falhar (ex: falta de API KEY), retorna erro explícito para o cliente
        String errorMessage = "⚠️ Desculpe, houve um erro ao se comunicar com o Assistente Literário no momento "
                + "(o modelo local no Ollama não está respondendo e o fallback do Google Gemini não pôde ser concluído ou está sem GEMINI_API_KEY configurada). "
                + "Por favor, verifique a conexão com o modelo e tente novamente.";
        return new EngineGenerationResult(errorMessage, "Erro de Conexão IA", Collections.emptyList());
    }

    private List<Book> detectBooksCitedInResponse(String responseText, List<Book> activeBooks) {
        String normResp = normalize(responseText);
        List<Book> cited = new ArrayList<>();
        for (Book b : activeBooks) {
            if (b.getAvailableStock() <= 0) continue;
            String normTitle = normalize(b.getTitle());
            if (normResp.contains(normTitle) || normResp.contains(normalize(b.getCode()))) {
                cited.add(b);
            }
        }
        return cited.stream().limit(maxBookCards).toList();
    }

    public Map<String, Object> formatMessageDTO(ChatMessage msg, List<Book> activeBooks) {
        Map<Long, Book> bookMap = activeBooks.stream().collect(Collectors.toMap(Book::getId, b -> b, (a, b) -> a));
        Map<String, Object> dto = new LinkedHashMap<>();
        dto.put("id", msg.getId());
        dto.put("sessionId", msg.getSessionId());
        dto.put("sender", msg.getSender());
        dto.put("message", msg.getMessage());
        dto.put("aiEngine", msg.getAiEngine());
        dto.put("feedback", msg.getFeedback());

        List<Map<String, Object>> booksList = new ArrayList<>();
        if (msg.getRecommendedBookIds() != null && !msg.getRecommendedBookIds().isBlank()) {
            for (String part : msg.getRecommendedBookIds().split(",")) {
                try {
                    Long bId = Long.parseLong(part.trim());
                    Book b = bookMap.get(bId);
                    if (b != null) {
                        Map<String, Object> bDto = new LinkedHashMap<>();
                        bDto.put("id", b.getId());
                        bDto.put("code", b.getCode());
                        bDto.put("title", b.getTitle());
                        bDto.put("author", b.getAuthor() != null ? b.getAuthor().getName() : "");
                        bDto.put("categories", b.getCategories().stream().map(Category::getName).toList());
                        bDto.put("price", b.getSellingPrice());
                        bDto.put("pages", b.getPages());
                        bDto.put("stock", b.getAvailableStock());
                        bDto.put("synopsis", b.getSynopsis());
                        booksList.add(bDto);
                    }
                } catch (NumberFormatException ignored) {
                }
            }
        }
        dto.put("recommendedBooks", booksList);
        return dto;
    }

    private String normalize(String text) {
        if (text == null) return "";
        String nfd = Normalizer.normalize(text.toLowerCase(Locale.ROOT), Normalizer.Form.NFD);
        return nfd.replaceAll("\\p{InCombiningDiacriticalMarks}+", "");
    }

    private String escapeJson(String input) {
        if (input == null) return "";
        return input.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "");
    }

    private String extractJsonField(String json, String fieldName) {
        if (json == null) return "";
        Pattern p = Pattern.compile("\"" + Pattern.quote(fieldName) + "\"\\s*:\\s*\"((?:\\\\.|[^\"\\\\])*)\"");
        Matcher m = p.matcher(json);
        if (m.find()) {
            return m.group(1)
                    .replace("\\n", "\n")
                    .replace("\\\"", "\"")
                    .replace("\\\\", "\\");
        }
        return "";
    }

    private record EngineGenerationResult(
            String text,
            String engineBadge,
            List<Book> referencedBooks
    ) {}
}
