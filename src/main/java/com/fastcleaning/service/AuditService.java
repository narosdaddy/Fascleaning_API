package com.fastcleaning.service;

import com.fastcleaning.model.AuditLog;
import com.fastcleaning.repository.AuditLogRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import jakarta.servlet.http.HttpServletRequest;
import java.util.List;

@Service
public class AuditService {

    @Autowired
    private AuditLogRepository auditLogRepository;

    public void logAction(Long userId, String username, String action, String resource, 
                         String resourceId, boolean success, String details) {
        
        HttpServletRequest request = null;
        try {
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes != null) {
                request = attributes.getRequest();
            }
        } catch (Exception e) {
            // Ignore si pas de contexte de requête
        }

        String ipAddress = request != null ? getClientIpAddress(request) : "unknown";
        String userAgent = request != null ? request.getHeader("User-Agent") : "unknown";

        AuditLog auditLog = new AuditLog(userId, username, action, resource, resourceId, 
                                        ipAddress, userAgent, success, details);
        
        auditLogRepository.save(auditLog);
    }

    public void logLogin(String username, boolean success, String details) {
        logAction(null, username, "LOGIN", "AUTH", null, success, details);
    }

    public void logLogout(String username) {
        logAction(null, username, "LOGOUT", "AUTH", null, true, "User logged out");
    }

    public void logDataAccess(Long userId, String username, String resource, String resourceId, boolean success) {
        logAction(userId, username, "READ", resource, resourceId, success, "Data access");
    }

    public void logDataModification(Long userId, String username, String resource, String resourceId, 
                                   String action, boolean success, String details) {
        logAction(userId, username, action, resource, resourceId, success, details);
    }

    public List<AuditLog> getAuditLogsByUser(Long userId) {
        return auditLogRepository.findByUserIdOrderByTimestampDesc(userId);
    }

    public List<AuditLog> getAuditLogsByAction(String action) {
        return auditLogRepository.findByActionOrderByTimestampDesc(action);
    }

    public List<AuditLog> getRecentAuditLogs(int limit) {
        return auditLogRepository.findTopNByOrderByTimestampDesc(limit);
    }

    private String getClientIpAddress(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty() && !"unknown".equalsIgnoreCase(xForwardedFor)) {
            return xForwardedFor.split(",")[0];
        }
        
        String xRealIp = request.getHeader("X-Real-IP");
        if (xRealIp != null && !xRealIp.isEmpty() && !"unknown".equalsIgnoreCase(xRealIp)) {
            return xRealIp;
        }
        
        return request.getRemoteAddr();
    }
} 