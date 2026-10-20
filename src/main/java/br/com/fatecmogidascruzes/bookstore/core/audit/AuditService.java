package br.com.fatecmogidascruzes.bookstore.core.audit;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class AuditService {

    private final AuditLogRepository auditLogRepository;

    public AuditService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    @Transactional
    public void log(String tableName, Long recordId, String operation, String oldData, String newData) {
        AuditLog log = new AuditLog();
        log.setTableName(tableName);
        log.setRecordId(recordId != null ? recordId : 0L);
        log.setOperation(operation);
        log.setUserId(1L);
        log.setOldData(oldData);
        log.setNewData(newData);
        log.setCreatedAt(LocalDateTime.now());
        auditLogRepository.save(log);
    }
}
