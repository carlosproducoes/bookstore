package br.com.fatecmogidascruzes.bookstore.chat.controllers;

import br.com.fatecmogidascruzes.bookstore.catalog.entities.Book;
import br.com.fatecmogidascruzes.bookstore.catalog.entities.Category;
import br.com.fatecmogidascruzes.bookstore.catalog.repositories.BookRepository;
import br.com.fatecmogidascruzes.bookstore.catalog.repositories.CategoryRepository;
import br.com.fatecmogidascruzes.bookstore.chat.entities.ChatMessage;
import br.com.fatecmogidascruzes.bookstore.chat.entities.ChatSession;
import br.com.fatecmogidascruzes.bookstore.chat.repositories.ChatMessageRepository;
import br.com.fatecmogidascruzes.bookstore.chat.usecases.EvaluateChatMessage;
import br.com.fatecmogidascruzes.bookstore.chat.usecases.ProcessChatMessage;
import br.com.fatecmogidascruzes.bookstore.chat.usecases.TrainRecommendationModel;
import br.com.fatecmogidascruzes.bookstore.core.exceptions.NotFoundException;
import br.com.fatecmogidascruzes.bookstore.customer.entities.Customer;
import br.com.fatecmogidascruzes.bookstore.customer.repositories.CustomerRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/chat")
public class ChatApiController {

    private final CustomerRepository customerRepository;
    private final CategoryRepository categoryRepository;
    private final BookRepository bookRepository;
    private final ChatMessageRepository chatMessageRepository;
    private final ProcessChatMessage processChatMessage;
    private final EvaluateChatMessage evaluateChatMessage;
    private final TrainRecommendationModel trainRecommendationModel;

    public ChatApiController(
            CustomerRepository customerRepository,
            CategoryRepository categoryRepository,
            BookRepository bookRepository,
            ChatMessageRepository chatMessageRepository,
            ProcessChatMessage processChatMessage,
            EvaluateChatMessage evaluateChatMessage,
            TrainRecommendationModel trainRecommendationModel
    ) {
        this.customerRepository = customerRepository;
        this.categoryRepository = categoryRepository;
        this.bookRepository = bookRepository;
        this.chatMessageRepository = chatMessageRepository;
        this.processChatMessage = processChatMessage;
        this.evaluateChatMessage = evaluateChatMessage;
        this.trainRecommendationModel = trainRecommendationModel;
    }

    private Long resolveLoggedCustomerId(HttpSession session) {
        Long id = (Long) session.getAttribute("LOGGED_CUSTOMER_ID");
        if (id == null) {
            id = 1L;
            session.setAttribute("LOGGED_CUSTOMER_ID", id);
        }
        return id;
    }

    @GetMapping("/state")
    public ResponseEntity<Map<String, Object>> getChatState(HttpSession session) {
        Long customerId = resolveLoggedCustomerId(session);
        Customer customer = customerRepository.findById(customerId)
                .orElseGet(() -> customerRepository.findAll().stream().findFirst().orElseThrow());
        ChatSession chatSession = processChatMessage.getOrCreateActiveSession(customer.getId());
        List<Book> activeBooks = bookRepository.findByIsActiveTrue();

        List<ChatMessage> sessionMessages = chatMessageRepository.findBySessionIdOrderByCreatedAtAscIdAsc(chatSession.getId());
        List<Map<String, Object>> formattedMessages = sessionMessages.stream()
                .map(m -> processChatMessage.formatMessageDTO(m, activeBooks))
                .toList();

        List<Map<String, Object>> allCategories = categoryRepository.findAll().stream()
                .map(c -> {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("id", c.getId());
                    m.put("name", c.getName());
                    boolean preferred = customer.getPreferredCategories().stream()
                            .anyMatch(pc -> pc.getId().equals(c.getId()));
                    m.put("preferred", preferred);
                    return m;
                })
                .toList();

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("customerId", customer.getId());
        response.put("customerName", customer.getName());
        response.put("sessionId", chatSession.getId());
        response.put("categories", allCategories);
        response.put("messages", formattedMessages);
        response.put("trainingStatus", trainRecommendationModel.getTrainingStatus(customer.getId()));
        return ResponseEntity.ok(response);
    }

    @PostMapping("/message")
    public ResponseEntity<Map<String, Object>> sendMessage(
            @RequestBody Map<String, String> payload,
            HttpSession session
    ) {
        Long customerId = resolveLoggedCustomerId(session);
        String message = payload.getOrDefault("message", "").trim();
        if (message.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Mensagem vazia"));
        }
        Map<String, Object> aiMessage = processChatMessage.execute(customerId, message);
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("aiMessage", aiMessage);
        response.put("trainingStatus", trainRecommendationModel.getTrainingStatus(customerId));
        return ResponseEntity.ok(response);
    }

    @PostMapping("/session/new")
    public ResponseEntity<Map<String, Object>> startNewSession(HttpSession session) {
        Long customerId = resolveLoggedCustomerId(session);
        ChatSession newSession = processChatMessage.startNewSession(customerId);
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("sessionId", newSession.getId());
        response.put("customerId", customerId);
        response.put("messages", Collections.emptyList());
        return ResponseEntity.ok(response);
    }

    @PostMapping("/messages/{id}/feedback")
    public ResponseEntity<Map<String, Object>> evaluateMessage(
            @PathVariable("id") Long messageId,
            @RequestBody Map<String, String> payload,
            HttpSession session
    ) {
        Long customerId = resolveLoggedCustomerId(session);
        String feedback = payload.getOrDefault("feedback", "HELPFUL");
        Map<String, Object> result = evaluateChatMessage.execute(messageId, feedback, customerId);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/preferences/toggle")
    @Transactional
    public ResponseEntity<Map<String, Object>> togglePreference(
            @RequestBody Map<String, Long> payload,
            HttpSession session
    ) {
        Long customerId = resolveLoggedCustomerId(session);
        Long categoryId = payload.get("categoryId");
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new NotFoundException("Cliente não encontrado."));
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new NotFoundException("Categoria não encontrada."));

        List<Category> prefs = new ArrayList<>(customer.getPreferredCategories());
        boolean removed = prefs.removeIf(c -> c.getId().equals(categoryId));
        if (!removed) {
            prefs.add(category);
        }
        customer.setPreferredCategories(prefs);
        customerRepository.save(customer);

        trainRecommendationModel.train("PREFERENCE_UPDATE_CUSTOMER_" + customerId);

        List<Map<String, Object>> allCategories = categoryRepository.findAll().stream()
                .map(c -> {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("id", c.getId());
                    m.put("name", c.getName());
                    boolean preferred = customer.getPreferredCategories().stream()
                            .anyMatch(pc -> pc.getId().equals(c.getId()));
                    m.put("preferred", preferred);
                    return m;
                })
                .toList();

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("categories", allCategories);
        response.put("trainingStatus", trainRecommendationModel.getTrainingStatus(customerId));
        return ResponseEntity.ok(response);
    }

    @PostMapping("/retrain")
    public ResponseEntity<Map<String, Object>> retrainModel(HttpSession session) {
        Long customerId = resolveLoggedCustomerId(session);
        Map<String, Object> status = trainRecommendationModel.train(TrainRecommendationModel.MANUAL_TRIGGER);
        return ResponseEntity.ok(status);
    }

    @GetMapping(value = "/dataset.jsonl", produces = MediaType.TEXT_PLAIN_VALUE)
    public ResponseEntity<String> downloadDataset() {
        String content = trainRecommendationModel.getDatasetJsonlContent();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"fine_tuning_dataset.jsonl\"")
                .body(content);
    }
}
