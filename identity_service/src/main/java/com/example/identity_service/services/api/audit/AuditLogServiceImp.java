package com.example.identity_service.services.api.audit;

import com.example.identity_service.entities.api.AuditLogEntity;
import com.example.identity_service.repositories.api.AuditLogRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class AuditLogServiceImp implements AuditLogService{
    @Autowired
    private AuditLogRepository auditLogRepository;

    // Tìm kiếm log với filter + phân trang
    public Page<AuditLogEntity> search(
            LocalDateTime from,
            LocalDateTime to,
            String username,
            String path,
            Integer status,
            Pageable pageable
    ) {
        return auditLogRepository.search(from, to, username, path, status, pageable);
    }

     // Lưu một bản ghi log mới
    public void save(AuditLogEntity log) {
        if (log.getId() == null) {
            log.setId(UUID.randomUUID().toString());
        }
        if (log.getOccurredAt() == null) {
            log.setOccurredAt(LocalDateTime.now());
        }
        auditLogRepository.save(log);
    }
}
