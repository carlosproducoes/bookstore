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
        String systemPrompt = buildRuntimeSystemPrompt(customer, activeBooks, allDeliveredOrders, allFeedbacks, sessionToCustomer);

        // 1. Tenta Ollama -> 2. Tenta Gemini -> 3. Retorna erro caso ambos falhem
        EngineGenerationResult generation = callOllamaOrGeminiFallback(systemPrompt, sessionMemory, userText, activeBooks);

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

    private String buildRuntimeSystemPrompt(
            Customer customer,
            List<Book> activeBooks,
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
        for (Book b : activeBooks) {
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
                    "{\"model\":\"%s\",\"stream\":false,\"options\":{\"temperature\":%.2f,\"top_p\":%.2f},\"messages\":%s}",
                    escapeJson(ollamaModelName), aiTemperature, aiTopP, messagesJson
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
