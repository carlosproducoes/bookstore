package br.com.fatecmogidascruzes.bookstore.chat.repositories;

import br.com.fatecmogidascruzes.bookstore.chat.entities.ChatMessage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {
    List<ChatMessage> findBySessionIdOrderByCreatedAtAscIdAsc(Long sessionId);
    List<ChatMessage> findTop8BySessionIdOrderByIdDesc(Long sessionId);
    List<ChatMessage> findByFeedbackIsNotNullOrderByIdAsc();
    long countByFeedback(String feedback);
    long countByFeedbackIsNotNull();
}
