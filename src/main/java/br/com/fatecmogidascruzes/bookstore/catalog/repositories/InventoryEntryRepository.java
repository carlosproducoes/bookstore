package br.com.fatecmogidascruzes.bookstore.catalog.repositories;

import br.com.fatecmogidascruzes.bookstore.catalog.entities.InventoryEntry;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InventoryEntryRepository extends JpaRepository<InventoryEntry, Long> {
    List<InventoryEntry> findByBookIdOrderByEntryDateAscIdAsc(Long bookId);
}
