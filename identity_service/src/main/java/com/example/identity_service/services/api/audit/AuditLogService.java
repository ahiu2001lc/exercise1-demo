package com.example.identity_service.services.api.audit;

import com.example.identity_service.entities.api.AuditLogEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;

public interface AuditLogService {

    Page<AuditLogEntity> search(
            LocalDateTime from,
            LocalDateTime to,
            String username,
            String path,
            Integer status,
            Pageable pageable
    );

    void save(AuditLogEntity log);

}
