package br.com.fatecmogidascruzes.bookstore.chat.repositories;

import br.com.fatecmogidascruzes.bookstore.chat.entities.ChatSession;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ChatSessionRepository extends JpaRepository<ChatSession, Long> {
    Optional<ChatSession> findFirstByCustomerIdAndEndedAtIsNullOrderByIdDesc(Long customerId);
    List<ChatSession> findByCustomerIdOrderByIdDesc(Long customerId);
}
