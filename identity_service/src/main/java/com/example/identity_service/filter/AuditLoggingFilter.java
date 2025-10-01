package com.example.identity_service.filter;

import com.example.identity_service.entities.api.AuditLogEntity;
import com.example.identity_service.services.api.audit.AuditLogService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.web.util.ContentCachingRequestWrapper;
import org.springframework.web.util.ContentCachingResponseWrapper;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@Component
public class AuditLoggingFilter implements Filter {

    @Autowired
    private AuditLogService auditLogService;

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    private final List<String> passwordFields = Arrays.asList("password", "newPassword");

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;

        ContentCachingRequestWrapper cachingRequest = new ContentCachingRequestWrapper(req);
        ContentCachingResponseWrapper cachingResponse = new ContentCachingResponseWrapper(res);

        String requestId = UUID.randomUUID().toString();

        try {
            chain.doFilter(cachingRequest, cachingResponse);
        } finally {
            try {
                AuditLogEntity log = new AuditLogEntity();
                log.setId(UUID.randomUUID().toString());
                log.setOccurredAt(LocalDateTime.now());
                log.setRequestId(requestId);
                log.setMethod(req.getMethod());
                log.setPath(req.getRequestURI() + (req.getQueryString() != null ? "?" + req.getQueryString() : ""));
                log.setStatus(res.getStatus());
                log.setIp(req.getRemoteAddr());
                log.setUserAgent(req.getHeader("User-Agent"));

                // Lấy username an toàn từ SecurityContext
                Authentication auth = SecurityContextHolder.getContext().getAuthentication();
                String username = (auth != null && auth.isAuthenticated() && auth.getName() != null)
                        ? auth.getName() : "anonymous";
                log.setUsername(username);

                // Payload: ưu tiên lấy response body (entity mới tạo)
                String payload = null;
                if ("POST".equalsIgnoreCase(req.getMethod()) || "PUT".equalsIgnoreCase(req.getMethod())) {
                    byte[] buf = cachingRequest.getContentAsByteArray();
                    if (buf.length > 0) {
                        payload = new String(buf, 0, buf.length, cachingRequest.getCharacterEncoding());

                        try {
                            ObjectMapper mapper = new ObjectMapper();
                            JsonNode root = mapper.readTree(payload);

                            // Hash password
                            BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
                            List<String> passwordFields = Arrays.asList("password", "newPassword");
                            for (String field : passwordFields) {
                                if (root.has(field)) {
                                    String raw = root.get(field).asText();
                                    ((ObjectNode) root).put(field, encoder.encode(raw));
                                }
                            }
                            payload = mapper.writeValueAsString(root);
                        } catch (Exception e) {
                            payload = "{}"; // Nếu parse lỗi, set rỗng
                        }
                    }
                }
                log.setPayload(payload != null ? payload : "{}");

                log.setPayload(payload);

                // Xác định action
                String action = resolveAction(req.getRequestURI(), req.getMethod());
                log.setAction(action);

                // Chỉ lưu các action thay đổi RBAC
                if (isRbacChange(action)) {
                    try {
                        auditLogService.save(log);
                    } catch (Exception e) {
                        e.printStackTrace(); // không làm chết request
                    }
                }

            } catch (Exception e) {
                e.printStackTrace(); // filter không fail request
            } finally {
                cachingResponse.copyBodyToResponse();
            }
        }
    }

    private boolean isRbacChange(String action) {
        if (action == null) return false;
        List<String> rbacActions = Arrays.asList(
                "USER_CREATE", "USER_UPDATE", "USER_DELETE",
                "ROLE_CREATE", "ROLE_UPDATE", "ROLE_DELETE", "ROLE_ASSIGN",
                "PERMISSION_CREATE", "PERMISSION_UPDATE", "PERMISSION_DELETE",
                "PERMISSION_ASSIGN", "PERMISSION_OVERRIDE",
                "RESOURCE_CREATE", "RESOURCE_ASSIGN"
        );
        return rbacActions.contains(action);
    }

    private String resolveAction(String uri, String method) {
        method = method.toUpperCase();
        // Bạn có thể giữ nguyên map các action như trước
        if ("/api/users".equals(uri) && "POST".equals(method)) return "USER_CREATE";
        if ("/api/users".equals(uri) && "GET".equals(method)) return "USER_LIST";
        if (uri.matches("^/api/users/[\\w-]+$") && "PUT".equals(method)) return "USER_UPDATE";
        if (uri.matches("^/api/users/[\\w-]+$") && "DELETE".equals(method)) return "USER_DELETE";
        if (uri.matches("^/api/users/[\\w-]+/password$") && "POST".equals(method)) return "PASSWORD_UPDATE";
        if (uri.matches("^/api/users/[\\w-]+/roles:assign$") && "POST".equals(method)) return "ROLE_ASSIGN";
        if (uri.matches("^/api/users/[\\w-]+/permissions:override$") && "POST".equals(method)) return "PERMISSION_OVERRIDE";
        if (uri.matches("^/api/users/[\\w-]+/permissions:effective$") && "GET".equals(method)) return "PERMISSION_EFFECTIVE";
        if ("/api/roles".equals(uri) && "POST".equals(method)) return "ROLE_CREATE";
        if ("/api/roles".equals(uri) && "GET".equals(method)) return "ROLE_LIST";
        if ("/api/permissions".equals(uri) && "POST".equals(method)) return "PERMISSION_CREATE";
        if ("/api/permissions".equals(uri) && "GET".equals(method)) return "PERMISSION_LIST";
        // Thêm các mapping khác nếu cần
        return null;
    }
}
