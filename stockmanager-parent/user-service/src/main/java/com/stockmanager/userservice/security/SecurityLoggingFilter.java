package com.stockmanager.userservice.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Filtre de logging pour la sécurité Enregistre toutes les tentatives
 * d'authentification et accès
 */
@Component
public class SecurityLoggingFilter extends OncePerRequestFilter {

    private static final Logger securityLogger = LoggerFactory.getLogger("SECURITY");

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        String requestId = UUID.randomUUID().toString().substring(0, 8);
        String ip = getClientIp(request);
        String method = request.getMethod();
        String uri = request.getURI().getPath();

        try {
            // Log de la requête entrante
            if (securityLogger.isDebugEnabled()) {
                securityLogger.debug("[{}] {} {} from {}", requestId, method, uri, ip);
            }

            filterChain.doFilter(request, response);

        } finally {
            // Log de la réponse
            int status = response.getStatus();
            if (status >= 400) {
                securityLogger.warn("[{}] {} {} - {} - IP: {}", requestId, method, uri, status, ip);
            } else if (securityLogger.isDebugEnabled()) {
                securityLogger.debug("[{}] {} {} - {} - IP: {}", requestId, method, uri, status, ip);
            }
        }
    }

    /**
     * Méthode pour journaliser les échecs d'authentification
     */
    public static void logAuthenticationFailure(String username, String ip, String reason) {
        securityLogger.warn("AUTHENTIFICATION FAILED - User: {} - IP: {} - Reason: {} - Time: {}",
                username, ip, reason, LocalDateTime.now());
    }

    /**
     * Méthode pour journaliser les succès d'authentification
     */
    public static void logAuthenticationSuccess(String username, String ip) {
        securityLogger.info("AUTHENTIFICATION SUCCESS - User: {} - IP: {} - Time: {}",
                username, ip, LocalDateTime.now());
    }

    /**
     * Méthode pour journaliser les accès non autorisés
     */
    public static void logAccessDenied(String username, String ip, String resource) {
        securityLogger.warn("ACCESS DENIED - User: {} - IP: {} - Resource: {} - Time: {}",
                username, ip, resource, LocalDateTime.now());
    }

    private String getClientIp(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
