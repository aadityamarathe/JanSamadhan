package com.jansamadhan.service;

import com.jansamadhan.common.PagedResponse;
import com.jansamadhan.entity.AuditLog;
import org.springframework.data.domain.Pageable;

public interface AuditLogService {
    void logAction(String userId, String action, String entityType, String entityId, String ipAddress, String details);
    PagedResponse<AuditLog> getAuditLogs(Pageable pageable);
}
