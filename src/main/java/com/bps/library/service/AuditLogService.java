package com.bps.library.service;

import com.bps.library.entity.AuditLog;
import com.bps.library.entity.User;
import com.bps.library.entity.enums.ActionType;
import com.bps.library.repository.AuditLogRepository;
import com.bps.library.repository.UserRepository;
import com.bps.library.util.SecurityUtils;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AuditLogService {

    private final AuditLogRepository auditLogRepository;
    private final UserRepository userRepository;
    private final SecurityUtils securityUtils;

    @Transactional
    public void logAction(Long userId, ActionType action, String entityType, Long entityId,
                          String description, HttpServletRequest request) {
        User user = null;
        if (userId != null) {
            user = userRepository.findById(userId).orElse(null);
        }

        AuditLog log = AuditLog.builder()
                .userId(userId)
                .userName(user != null ? user.getNama() : "System")
                .userRole(user != null ? user.getRole().name() : null)
                .action(action)
                .entityType(entityType)
                .entityId(entityId)
                .description(description)
                .ipAddress(getClientIP(request))
                .build();

        auditLogRepository.save(log);
    }

    public List<AuditLog> getAllLogs() {
        User currentUser = securityUtils.getCurrentUser();

        if (!currentUser.isAdmin()) {
            throw new com.bps.library.exception.UnauthorizedException(
                    "Hanya admin yang dapat melihat semua log");
        }

        return auditLogRepository.findAll();
    }

    public List<AuditLog> getRecentLogs(int days) {
        User currentUser = securityUtils.getCurrentUser();

        if (!currentUser.isAdmin()) {
            throw new com.bps.library.exception.UnauthorizedException(
                    "Hanya admin yang dapat melihat log");
        }

        LocalDateTime since = LocalDateTime.now().minusDays(days);
        return auditLogRepository.findRecentLogs(since);
    }

    public List<AuditLog> getLogsByUser(Long userId) {
        User currentUser = securityUtils.getCurrentUser();

        if (!currentUser.isAdmin() && !currentUser.getId().equals(userId)) {
            throw new com.bps.library.exception.UnauthorizedException(
                    "Anda tidak memiliki akses ke log user ini");
        }

        return auditLogRepository.findByUserId(userId);
    }

    public List<AuditLog> getLogsByEntity(String entityType, Long entityId) {
        User currentUser = securityUtils.getCurrentUser();

        if (!currentUser.isAdmin()) {
            throw new com.bps.library.exception.UnauthorizedException(
                    "Hanya admin yang dapat melihat log entitas");
        }

        return auditLogRepository.findByEntity(entityType, entityId);
    }

    private String getClientIP(HttpServletRequest request) {
        String xfHeader = request.getHeader("X-Forwarded-For");
        if (xfHeader == null) {
            return request.getRemoteAddr();
        }
        return xfHeader.split(",")[0];
    }
}