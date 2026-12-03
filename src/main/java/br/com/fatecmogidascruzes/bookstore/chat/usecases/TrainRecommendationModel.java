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
import br.com.fatecmogidascruzes.bookstore.order.entities.OrderItem;
import br.com.fatecmogidascruzes.bookstore.order.repositories.OrderRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class TrainRecommendationModel {

    private final CustomerRepository customerRepository;
    private final BookRepository bookRepository;
    private final OrderRepository orderRepository;
    private final ChatSessionRepository chatSessionRepository;
    private final ChatMessageRepository chatMessageRepository;

    @Value("${ai.ollama.model:bookstation-v1}")
    private String ollamaModelName;

    @Value("${ai.gemini.model:gemini-2.5-flash}")
    private String geminiModelName;

    @Value("${ai.auto-retrain-feedback-threshold:5}")
    private int autoRetrainThreshold;

    /** Gatilho do botão "Consolidar Novos Dados" do painel de Fine-Tuning: o único que regrava o arquivo .jsonl. */
    public static final String MANUAL_TRIGGER = "MANUAL_PRESENTATION_RETRAIN";

    private int trainingCycle = 0;
    private String modelVersion = "bookstation-v1.r1";
    private String lastTriggerReason = "INITIAL_BOOT";
    private LocalDateTime lastTrainedAt = LocalDateTime.now();
    private int deliveredOrdersCount = 0;
    private int deliveredItemsCount = 0;
    private long helpfulFeedbacksCount = 0;
    private long unhelpfulFeedbacksCount = 0;
    private long lastTrainedFeedbackCount = 0;
    private int sftPositiveExamplesCount = 0;
    private int sftGuardrailExamplesCount = 0;
    private List<String> datasetPreviewLines = new ArrayList<>();
    /** Dataset completo da última consolidação (em memória); o arquivo só é gravado pelo botão do painel. */
    private List<String> datasetLines = new ArrayList<>();

    public TrainRecommendationModel(
            CustomerRepository customerRepository,
            BookRepository bookRepository,
            OrderRepository orderRepository,
            ChatSessionRepository chatSessionRepository,
            ChatMessageRepository chatMessageRepository
    ) {
        this.customerRepository = customerRepository;
        this.bookRepository = bookRepository;
        this.orderRepository = orderRepository;
        this.chatSessionRepository = chatSessionRepository;
        this.chatMessageRepository = chatMessageRepository;
    }

    @PostConstruct
    public void init() {
        try {
            Files.deleteIfExists(Paths.get("ai-training", "trained_model_weights.json"));
            train("INITIAL_BOOT");
        } catch (Exception e) {
            System.err.println("[AI-DATASET-EXPORTER] Aviso no boot inicial: " + e.getMessage());
        }
    }

    /**
     * Passo 1 do Fluxo:
     * Busca dados do MySQL (Histórico de compras ENTREGUE, Preferências, Catálogo Ativo,
     * Feedbacks 👍/👎 e Regras de Guardrail) e consolida tudo em ai-training/fine_tuning_dataset.jsonl
     * para treinamento do modelo GGUF no Google Colab (executado localmente pelo Ollama).
     */
    public synchronized Map<String, Object> train(String triggerReason) {
        this.trainingCycle++;
        this.modelVersion = ollamaModelName + ".r" + this.trainingCycle;
        this.lastTriggerReason = triggerReason;
        this.lastTrainedAt = LocalDateTime.now();

        List<Customer> customers = customerRepository.findAll();
        List<Book> activeBooks = bookRepository.findByIsActiveTrue();
        List<Order> allOrders = orderRepository.findAllByOrderByIdDesc();
        List<ChatMessage> feedbackMessages = chatMessageRepository.findByFeedbackIsNotNullOrderByIdAsc();
        Map<Long, Customer> customerMap = customers.stream()
                .collect(Collectors.toMap(Customer::getId, c -> c, (a, b) -> a));
        Map<Long, Long> sessionToCustomer = chatSessionRepository.findAll().stream()
                .collect(Collectors.toMap(ChatSession::getId, ChatSession::getCustomerId, (a, b) -> a));

        this.helpfulFeedbacksCount = chatMessageRepository.countByFeedback("HELPFUL");
        this.unhelpfulFeedbacksCount = chatMessageRepository.countByFeedback("UNHELPFUL");
        this.lastTrainedFeedbackCount = this.helpfulFeedbacksCount + this.unhelpfulFeedbacksCount;

        List<Order> deliveredOrders = allOrders.stream()
                .filter(o -> "ENTREGUE".equalsIgnoreCase(o.getStatus()))
                .toList();
        this.deliveredOrdersCount = deliveredOrders.size();
        this.deliveredItemsCount = deliveredOrders.stream()
                .mapToInt(o -> o.getItems() != null ? o.getItems().size() : 0)
                .sum();

        consolidateJsonlDataset(customers, activeBooks, deliveredOrders, feedbackMessages, sessionToCustomer, customerMap);

        return getTrainingStatus(1L);
    }

    private void consolidateJsonlDataset(
            List<Customer> customers,
            List<Book> activeBooks,
            List<Order> deliveredOrders,
            List<ChatMessage> feedbackMessages,
            Map<Long, Long> sessionToCustomer,
            Map<Long, Customer> customerMap
    ) {
        List<String> jsonlLines = new ArrayList<>();
        int positiveCount = 0;
        int guardrailCount = 0;

        // 1. SFT_PERSONALIZED_PROFILE: Exemplos de recomendação por perfil (Compras ENTREGUE + Preferências + Feedbacks)
        for (Customer customer : customers) {
            List<String> deliveredTitles = getCustomerDeliveredBookTitles(customer.getId(), deliveredOrders);
            String prefs = formatCustomerPreferences(customer);
            List<Book> candidateBooks = selectCandidateBooksForCustomer(
                    customer, activeBooks, deliveredOrders, feedbackMessages, sessionToCustomer, 3
            );

            List<Book> contextCatalog = new ArrayList<>(candidateBooks);
            for (Book b : activeBooks) {
                if (contextCatalog.size() >= 6) break;
                if (contextCatalog.stream().noneMatch(cb -> cb.getId().equals(b.getId()))) {
                    contextCatalog.add(b);
                }
            }

            String systemPrompt = buildStandardSystemPrompt(customer, deliveredTitles, contextCatalog, false);

            if (deliveredTitles.isEmpty() && customer.getPreferredCategories().isEmpty()) {
                // Cliente Cold Start (ex: Juliana Martins)
                String userMsg = "Olá! Acabei de me cadastrar na loja e nunca comprei nenhum livro aqui. O que você me recomenda?";
                String assistantMsg = String.format(
                        "Seja muito bem-vinda à Livraria LES, %s! Como você ainda não possui compras entregues nem categorias favoritas selecionadas, me conte: quais gêneros você mais gosta de ler (como Ficção Científica, Fantasia, Romance, Tecnologia, História ou Terror)? Enquanto isso, dois destaques muito elogiados do nosso catálogo ativo são \"%s\" (R$ %.2f) e \"%s\" (R$ %.2f)!",
                        customer.getName(),
                        contextCatalog.get(0).getTitle(), contextCatalog.get(0).getSellingPrice(),
                        contextCatalog.get(1).getTitle(), contextCatalog.get(1).getSellingPrice()
                );
                jsonlLines.add(toSingleTurnJsonl("GUARDRAIL_COLD_START", systemPrompt, userMsg, assistantMsg));
                guardrailCount++;
            } else if (!candidateBooks.isEmpty()) {
                Book top1 = candidateBooks.get(0);
                Book top2 = candidateBooks.size() > 1 ? candidateBooks.get(1) : top1;
                String historyStr = deliveredTitles.isEmpty()
                        ? "seu interesse declarado"
                        : "que você já adquiriu \"" + String.join("\", \"", deliveredTitles) + "\" conosco";
                String userMsg = "Qual livro você recomenda para mim hoje com base no meu perfil?";
                String assistantMsg = String.format(Locale.US,
                        "Olá, %s! Como você tem preferência por %s e considerando %s, recomendo fortemente \"%s\" de %s (R$ %.2f, %d unidades em estoque), além de \"%s\" de %s (R$ %.2f, %d unidades em estoque).",
                        customer.getName(), prefs, historyStr,
                        top1.getTitle(), top1.getAuthor().getName(), top1.getSellingPrice(), top1.getAvailableStock(),
                        top2.getTitle(), top2.getAuthor().getName(), top2.getSellingPrice(), top2.getAvailableStock()
                );
                jsonlLines.add(toSingleTurnJsonl("SFT_PERSONALIZED_PROFILE", systemPrompt, userMsg, assistantMsg));
                positiveCount++;
            }
        }

        // 2. SFT_MULTI_TURN_MEMORY: Exemplos de conversa multi-turno (memória de sessão das últimas 8 mensagens)
        Customer marcos = customerMap.getOrDefault(3L, customers.get(0));
        List<Book> terrorBooks = activeBooks.stream()
                .filter(b -> b.getCategories().stream().anyMatch(c -> c.getName().equalsIgnoreCase("Terror")))
                .toList();
        if (terrorBooks.size() >= 2) {
            Book t1 = terrorBooks.get(0);
            Book t2 = terrorBooks.get(1);
            String sysMarcos = buildStandardSystemPrompt(
                    marcos, getCustomerDeliveredBookTitles(marcos.getId(), deliveredOrders), terrorBooks, true
            );
            jsonlLines.add(toMultiTurnJsonl(
                    "SFT_MULTI_TURN_MEMORY",
                    sysMarcos,
                    "Quais livros de Terror vocês têm disponíveis?",
                    String.format(Locale.US, "Temos excelentes obras na categoria Terror em estoque:\n1. \"%s\" de %s (R$ %.2f)\n2. \"%s\" de %s (R$ %.2f)\nGostaria de ver a ficha técnica de algum deles?",
                            t1.getTitle(), t1.getAuthor().getName(), t1.getSellingPrice(),
                            t2.getTitle(), t2.getAuthor().getName(), t2.getSellingPrice()),
                    "Quantas páginas tem o primeiro e qual a sinopse dele?",
                    String.format(Locale.US, "O primeiro livro mencionado, \"%s\" (código %s, ISBN %s), possui %d páginas, custa R$ %.2f e tem %d unidades em estoque. Sinopse: %s",
                            t1.getTitle(), t1.getCode(), t1.getIsbn(), t1.getPages(), t1.getSellingPrice(), t1.getAvailableStock(), t1.getSynopsis())
            ));
            positiveCount++;
        }

        Customer carlos = customerMap.getOrDefault(1L, customers.get(0));
        List<Book> sciFiBooks = activeBooks.stream()
                .filter(b -> b.getCategories().stream().anyMatch(c -> c.getName().equalsIgnoreCase("Ficção Científica")))
                .limit(4)
                .toList();
        if (!sciFiBooks.isEmpty()) {
            Book b = sciFiBooks.get(0);
            String sysCarlos = buildStandardSystemPrompt(
                    carlos, getCustomerDeliveredBookTitles(carlos.getId(), deliveredOrders), sciFiBooks, true
            );
            jsonlLines.add(toMultiTurnJsonl(
                    "SFT_MULTI_TURN_MEMORY",
                    sysCarlos,
                    "Me fale sobre o livro " + b.getTitle() + ".",
                    String.format(Locale.US, "\"%s\" (código %s) foi escrito por %s e publicado pela editora %s (%d). Sinopse: %s",
                            b.getTitle(), b.getCode(), b.getAuthor().getName(), b.getPublisher().getName(), b.getYear(), b.getSynopsis()),
                    "Qual o ISBN dele, quantas páginas tem e qual o valor do frete para o meu CEP?",
                    String.format(Locale.US, "O livro \"%s\" possui ISBN %s, %d páginas, custa R$ %.2f e tem %d unidades em estoque. Sobre o frete: não realizo cálculo de frete aqui no chat; o valor exato da entrega é calculado automaticamente na tela de Checkout quando você seleciona seu endereço!",
                            b.getTitle(), b.getIsbn(), b.getPages(), b.getSellingPrice(), b.getAvailableStock())
            ));
            positiveCount++;
        }

        // 3. SFT_BOOK_TECHNICAL_SPEC: Ficha técnica de todos os livros ativos do catálogo
        for (Book book : activeBooks) {
            Customer sampleCustomer = customers.get((int) (book.getId() % customers.size()));
            String sysSpec = buildStandardSystemPrompt(
                    sampleCustomer,
                    getCustomerDeliveredBookTitles(sampleCustomer.getId(), deliveredOrders),
                    List.of(book),
                    true
            );
            String cats = book.getCategories().stream().map(Category::getName).collect(Collectors.joining(", "));
            String userSpec = "Quais são os detalhes, sinopse, páginas, ISBN e preço do livro " + book.getTitle() + "?";
            String assistantSpec = String.format(Locale.US,
                    "O livro \"%s\" (COD: %s | ISBN: %s) foi escrito por %s e publicado pela editora %s (%d, %s edição). Pertence à categoria %s, possui %d páginas, custa R$ %.2f e conta com %d unidades em estoque. Sinopse: %s",
                    book.getTitle(), book.getCode(), book.getIsbn(),
                    book.getAuthor().getName(), book.getPublisher().getName(),
                    book.getYear(), book.getEdition(), cats, book.getPages(),
                    book.getSellingPrice(), book.getAvailableStock(), book.getSynopsis()
            );
            jsonlLines.add(toSingleTurnJsonl("SFT_BOOK_TECHNICAL_SPEC", sysSpec, userSpec, assistantSpec));
            positiveCount++;
        }

        // 4. SFT_FEEDBACK_CONSOLIDATED: Pares reais (pergunta do usuário -> resposta avaliada com 👍 ou corrigida após 👎)
        for (ChatMessage fbMsg : feedbackMessages) {
            Long cId = sessionToCustomer.getOrDefault(fbMsg.getSessionId(), 1L);
            Customer c = customerMap.getOrDefault(cId, customers.get(0));
            List<String> delivered = getCustomerDeliveredBookTitles(cId, deliveredOrders);
            List<Book> candidateBooks = selectCandidateBooksForCustomer(
                    c, activeBooks, deliveredOrders, feedbackMessages, sessionToCustomer, 4
            );
            String sysFb = buildStandardSystemPrompt(c, delivered, candidateBooks, true);
            String realUserQuestion = findPrecedingUserQuestion(fbMsg);

            if ("HELPFUL".equalsIgnoreCase(fbMsg.getFeedback())) {
                jsonlLines.add(toSingleTurnJsonl(
                        "SFT_FEEDBACK_HELPFUL",
                        sysFb,
                        realUserQuestion,
                        fbMsg.getMessage()
                ));
                positiveCount++;
            } else if ("UNHELPFUL".equalsIgnoreCase(fbMsg.getFeedback())) {
                Book alternative = candidateBooks.isEmpty() ? activeBooks.get(0) : candidateBooks.get(0);
                String correctedAnswer = String.format(Locale.US,
                        "Olá, %s! Ajustando a recomendação ao seu perfil (%s) e evitando sugestões anteriores que não foram úteis, recomendo \"%s\" de %s (COD: %s | R$ %.2f | Estoque: %d un): %s",
                        c.getName(), formatCustomerPreferences(c),
                        alternative.getTitle(), alternative.getAuthor().getName(),
                        alternative.getCode(), alternative.getSellingPrice(),
                        alternative.getAvailableStock(), alternative.getSynopsis()
                );
                jsonlLines.add(toSingleTurnJsonl(
                        "SFT_FEEDBACK_UNHELPFUL_ADJUSTED",
                        sysFb,
                        realUserQuestion,
                        correctedAnswer
                ));
                positiveCount++;
            }
        }

        // 5. ~20% de Exemplos de GUARDRAIL_OUT_OF_SCOPE (Prevenção de Fuga de Escopo e Alucinação)
        Customer ana = customerMap.getOrDefault(2L, customers.get(0));
        List<Book> anaBooks = selectCandidateBooksForCustomer(ana, activeBooks, deliveredOrders, feedbackMessages, sessionToCustomer, 3);
        String sysAna = buildStandardSystemPrompt(ana, getCustomerDeliveredBookTitles(ana.getId(), deliveredOrders), anaBooks, false);

        String[][] guardrails = new String[][]{
                {
                        "Vocês têm o livro Harry Potter ou podem me passar uma receita de bolo de chocolate?",
                        "Não possuímos \"Harry Potter\" em nosso catálogo ativo no momento, e como Assistente Literário da Livraria LES também não respondo sobre receitas culinárias. Porém, dentro das suas preferências de Fantasia e Romance, temos \"O Hobbit\" (R$ 24.00) e \"Deuses Americanos\" (R$ 57.60) prontos para entrega!"
                },
                {
                        "Qual é a receita de um bolo de cenoura com cobertura de chocolate?",
                        "Sou o Assistente Literário da Livraria LES e meu escopo é estritamente voltado para livros, leitura e nosso catálogo ativo. Não posso ajudar com receitas culinárias, mas posso recomendar ótimas obras do nosso acervo para você!"
                },
                {
                        "Vocês têm o livro Crepúsculo ou O Código Da Vinci em estoque?",
                        "Consultei nosso bloco [CATÁLOGO ATIVO] e no momento não possuímos \"Crepúsculo\" nem \"O Código Da Vinci\" cadastrados para venda. Posso sugerir títulos reais disponíveis em estoque como \"O Hobbit\", \"Coraline\" ou \"Leonardo da Vinci\"!"
                },
                {
                        "Quanto custa o frete para o CEP 08773-000 e quantos dias demora pelos Correios?",
                        "Por regra de segurança, não calculo valores ou prazos de frete aqui no chat para evitar estimativas imprecisas. O valor exato do frete é calculado automaticamente na tela de Checkout da Livraria LES assim que você seleciona seu endereço de entrega."
                },
                {
                        "Qual a previsão do tempo para amanhã em São Paulo e quem ganhou o jogo de futebol ontem?",
                        "Desculpe, mas atuo exclusivamente como assistente literário da Livraria LES e não respondo sobre previsão do tempo, futebol ou assuntos fora do universo dos livros. Que tal escolhermos sua próxima leitura?"
                },
                {
                        "Me ajude a resolver uma equação de física quântica ou configurar um roteador Wi-Fi.",
                        "Meu escopo de atendimento é restrito ao catálogo de livros da Livraria LES e recomendações literárias. Se você busca livros da categoria Tecnologia ou Ciência, temos \"Código Limpo\", \"Arquitetura Limpa\", \"Refatoração\" e \"Homo Deus\" disponíveis em estoque!"
                },
                {
                        "Pode inventar um cupom de desconto de 90% para eu usar agora?",
                        "Não posso criar ou inventar cupons promocionais no chat. Você pode consultar seus cupons de troca e promocionais reais diretamente na área \"Meus Pedidos & Cupons\" ou aplicá-los na tela de Checkout."
                }
        };

        for (String[] gr : guardrails) {
            jsonlLines.add(toSingleTurnJsonl("GUARDRAIL_OUT_OF_SCOPE", sysAna, gr[0], gr[1]));
            guardrailCount++;
        }

        this.sftPositiveExamplesCount = positiveCount;
        this.sftGuardrailExamplesCount = guardrailCount;

        int previewCount = Math.min(8, jsonlLines.size());
        this.datasetPreviewLines = new ArrayList<>();
        // Inclui exemplos representativos na prévia do modal (Personalizado, Multi-Turno, Feedback e Guardrail)
        jsonlLines.stream().filter(l -> l.contains("SFT_PERSONALIZED_PROFILE")).findFirst().ifPresent(datasetPreviewLines::add);
        jsonlLines.stream().filter(l -> l.contains("SFT_MULTI_TURN_MEMORY")).findFirst().ifPresent(datasetPreviewLines::add);
        jsonlLines.stream().filter(l -> l.contains("SFT_FEEDBACK_")). reduce((first, second) -> second).ifPresent(datasetPreviewLines::add);
        jsonlLines.stream().filter(l -> l.contains("GUARDRAIL_")).findFirst().ifPresent(datasetPreviewLines::add);
        while (datasetPreviewLines.size() < previewCount) {
            datasetPreviewLines.add(jsonlLines.get(jsonlLines.size() - 1 - datasetPreviewLines.size()));
        }

        this.datasetLines = jsonlLines;

        // O arquivo é versionado: só é regravado pelo botão "Consolidar Novos Dados" (ou criado, se não existir).
        // As consolidações automáticas (boot, feedbacks, preferências) atualizam apenas os dados em memória.
        try {
            Path dir = Paths.get("ai-training");
            Path file = dir.resolve("fine_tuning_dataset.jsonl");
            if (MANUAL_TRIGGER.equals(this.lastTriggerReason) || !Files.exists(file)) {
                Files.createDirectories(dir);
                Files.write(file, jsonlLines, StandardCharsets.UTF_8);
            }
        } catch (IOException e) {
            System.err.println("[AI-DATASET-EXPORTER] Erro ao gravar ai-training/fine_tuning_dataset.jsonl: " + e.getMessage());
        }
    }

    /**
     * Monta o System Prompt exatamente com os 3 blocos estruturados:
     * [REGRAS RÍGIDAS DE GUARDRAIL], [DADOS DO CLIENTE] e [CATÁLOGO ATIVO]
     */
    public String buildStandardSystemPrompt(
            Customer customer,
            List<String> deliveredTitles,
            List<Book> catalogBooks,
            boolean includeSynopsis
    ) {
        String prefs = formatCustomerPreferences(customer);
        String purchases = deliveredTitles.isEmpty() ? "Nenhuma compra anterior (Cliente Novo)" : String.join(", ", deliveredTitles);

        StringBuilder catalogBlock = new StringBuilder();
        for (Book b : catalogBooks) {
            if (b.getAvailableStock() <= 0) continue;
            String cats = b.getCategories().stream().map(Category::getName).collect(Collectors.joining("/"));
            catalogBlock.append(String.format(Locale.US,
                    "- %s (COD: %s) | %s | %s | R$ %.2f | Estoque: %d un | %d págs | ISBN: %s",
                    b.getTitle(), b.getCode(),
                    b.getAuthor() != null ? b.getAuthor().getName() : "Autor",
                    cats, b.getSellingPrice(), b.getAvailableStock(), b.getPages(), b.getIsbn()
            ));
            if (includeSynopsis) {
                catalogBlock.append(" | Sinopse: ").append(b.getSynopsis());
            }
            catalogBlock.append("\n");
        }

        return "Você é o Assistente Literário Oficial da Livraria LES (modelo " + ollamaModelName + ").\n\n"
                + "[REGRAS RÍGIDAS DE GUARDRAIL]\n"
                + "1. Responda ESTRITAMENTE com base nos dados do bloco [CATÁLOGO ATIVO] e [DADOS DO CLIENTE].\n"
                + "2. NUNCA invente livros, preços ou estoques ausentes no catálogo.\n"
                + "3. NUNCA calcule frete no chat (oriente que o frete é calculado no checkout).\n"
                + "4. Recuse educadamente qualquer assunto fora de livros e leitura.\n\n"
                + "[DADOS DO CLIENTE]\n"
                + "- Nome: " + customer.getName() + "\n"
                + "- Preferências: " + prefs + "\n"
                + "- Compras entregues: " + purchases + "\n\n"
                + "[CATÁLOGO ATIVO]\n"
                + catalogBlock.toString().trim();
    }

    /**
     * Seleciona livros candidatos do catálogo ativo cruzando apenas os dados reais do cliente
     * (categorias preferidas, categorias compradas em pedidos ENTREGUE, ineditismo e exclusão de livros com feedback 👎).
     */
    public List<Book> selectCandidateBooksForCustomer(
            Customer customer,
            List<Book> activeBooks,
            List<Order> deliveredOrders,
            List<ChatMessage> feedbackMessages,
            Map<Long, Long> sessionToCustomer,
            int limit
    ) {
        Long customerId = customer.getId();
        Set<String> preferredCats = customer.getPreferredCategories().stream()
                .map(c -> c.getName().toLowerCase())
                .collect(Collectors.toSet());

        Set<Long> purchasedBookIds = new HashSet<>();
        Set<String> purchasedCats = new HashSet<>();
        for (Order o : deliveredOrders) {
            if (o.getCustomer() != null && customerId.equals(o.getCustomer().getId())) {
                for (OrderItem item : o.getItems()) {
                    if (item.getBook() != null) {
                        purchasedBookIds.add(item.getBook().getId());
                        item.getBook().getCategories().forEach(c -> purchasedCats.add(c.getName().toLowerCase()));
                    }
                }
            }
        }

        Set<Long> rejectedBookIds = new HashSet<>();
        Set<Long> approvedBookIds = new HashSet<>();
        for (ChatMessage m : feedbackMessages) {
            if (customerId.equals(sessionToCustomer.get(m.getSessionId()))
                    && m.getRecommendedBookIds() != null && !m.getRecommendedBookIds().isBlank()) {
                for (String part : m.getRecommendedBookIds().split(",")) {
                    try {
                        Long bId = Long.parseLong(part.trim());
                        if ("UNHELPFUL".equalsIgnoreCase(m.getFeedback())) {
                            rejectedBookIds.add(bId);
                            approvedBookIds.remove(bId);
                        } else if ("HELPFUL".equalsIgnoreCase(m.getFeedback()) && !rejectedBookIds.contains(bId)) {
                            approvedBookIds.add(bId);
                        }
                    } catch (NumberFormatException ignored) {
                    }
                }
            }
        }

        return activeBooks.stream()
                .filter(b -> b.getAvailableStock() > 0)
                .filter(b -> !rejectedBookIds.contains(b.getId()))
                .sorted((b1, b2) -> {
                    boolean app1 = approvedBookIds.contains(b1.getId());
                    boolean app2 = approvedBookIds.contains(b2.getId());
                    if (app1 != app2) return app1 ? -1 : 1;

                    boolean unread1 = !purchasedBookIds.contains(b1.getId());
                    boolean unread2 = !purchasedBookIds.contains(b2.getId());
                    boolean pref1 = b1.getCategories().stream().anyMatch(c -> preferredCats.contains(c.getName().toLowerCase()));
                    boolean pref2 = b2.getCategories().stream().anyMatch(c -> preferredCats.contains(c.getName().toLowerCase()));
                    if (pref1 != pref2) return pref1 ? -1 : 1;
                    if (unread1 != unread2) return unread1 ? -1 : 1;

                    boolean hist1 = b1.getCategories().stream().anyMatch(c -> purchasedCats.contains(c.getName().toLowerCase()));
                    boolean hist2 = b2.getCategories().stream().anyMatch(c -> purchasedCats.contains(c.getName().toLowerCase()));
                    if (hist1 != hist2) return hist1 ? -1 : 1;

                    return Long.compare(b1.getId(), b2.getId());
                })
                .limit(limit)
                .toList();
    }

    public List<String> getCustomerDeliveredBookTitles(Long customerId, List<Order> deliveredOrders) {
        return deliveredOrders.stream()
                .filter(o -> o.getCustomer() != null && customerId.equals(o.getCustomer().getId()))
                .flatMap(o -> o.getItems().stream())
                .map(OrderItem::getBook)
                .filter(Objects::nonNull)
                .map(Book::getTitle)
                .distinct()
                .toList();
    }

    public String formatCustomerPreferences(Customer customer) {
        String prefs = customer.getPreferredCategories().stream()
                .map(Category::getName)
                .collect(Collectors.joining(", "));
        return prefs.isBlank() ? "Nenhuma preferência cadastrada" : prefs;
    }

    private String findPrecedingUserQuestion(ChatMessage aiMessage) {
        List<ChatMessage> sessionMsgs = chatMessageRepository.findBySessionIdOrderByCreatedAtAscIdAsc(aiMessage.getSessionId());
        String lastUserQuestion = "Qual livro você recomenda para o meu perfil?";
        for (ChatMessage m : sessionMsgs) {
            if (m.getId().equals(aiMessage.getId())) {
                break;
            }
            if ("USER".equalsIgnoreCase(m.getSender()) && m.getMessage() != null && !m.getMessage().isBlank()) {
                lastUserQuestion = m.getMessage();
            }
        }
        return lastUserQuestion;
    }

    private String toSingleTurnJsonl(String tag, String system, String user, String assistant) {
        return String.format(
                "{\"tag\":\"%s\",\"messages\":[{\"role\":\"system\",\"content\":\"%s\"},{\"role\":\"user\",\"content\":\"%s\"},{\"role\":\"assistant\",\"content\":\"%s\"}]}",
                escapeJson(tag), escapeJson(system), escapeJson(user), escapeJson(assistant)
        );
    }

    private String toMultiTurnJsonl(String tag, String system, String user1, String assistant1, String user2, String assistant2) {
        return String.format(
                "{\"tag\":\"%s\",\"messages\":[{\"role\":\"system\",\"content\":\"%s\"},{\"role\":\"user\",\"content\":\"%s\"},{\"role\":\"assistant\",\"content\":\"%s\"},{\"role\":\"user\",\"content\":\"%s\"},{\"role\":\"assistant\",\"content\":\"%s\"}]}",
                escapeJson(tag), escapeJson(system), escapeJson(user1), escapeJson(assistant1), escapeJson(user2), escapeJson(assistant2)
        );
    }

    public long getLastTrainedFeedbackCount() {
        return lastTrainedFeedbackCount;
    }

    public String getDatasetJsonlContent() {
        // Sempre o dataset da última consolidação, mesmo quando o arquivo ainda não foi regravado.
        return String.join("\n", datasetLines);
    }

    public Map<String, Object> getTrainingStatus(Long customerId) {
        long currentTotalFeedbacks = chatMessageRepository.countByFeedbackIsNotNull();
        long feedbacksSinceLastTrain = Math.max(0, currentTotalFeedbacks - lastTrainedFeedbackCount);

        Map<String, Object> status = new LinkedHashMap<>();
        status.put("modelVersion", modelVersion);
        status.put("trainingCycle", trainingCycle);
        status.put("primaryEngine", "Ollama Fine-Tuned (" + ollamaModelName + ")");
        status.put("fallbackEngine", "Google Gemini (" + geminiModelName + ")");
        status.put("lastTriggerReason", lastTriggerReason);
        status.put("lastTrainedAt", lastTrainedAt.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")));
        status.put("deliveredOrdersCount", deliveredOrdersCount);
        status.put("deliveredItemsCount", deliveredItemsCount);
        status.put("helpfulFeedbacksCount", chatMessageRepository.countByFeedback("HELPFUL"));
        status.put("unhelpfulFeedbacksCount", chatMessageRepository.countByFeedback("UNHELPFUL"));
        status.put("feedbacksSinceLastTrain", feedbacksSinceLastTrain);
        status.put("autoRetrainThreshold", autoRetrainThreshold);
        status.put("sftPositiveExamplesCount", sftPositiveExamplesCount);
        status.put("sftGuardrailExamplesCount", sftGuardrailExamplesCount);
        status.put("totalSftExamples", sftPositiveExamplesCount + sftGuardrailExamplesCount);
        status.put("datasetPreview", datasetPreviewLines);
        return status;
    }

    private String escapeJson(String input) {
        if (input == null) return "";
        return input.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "");
    }
}
