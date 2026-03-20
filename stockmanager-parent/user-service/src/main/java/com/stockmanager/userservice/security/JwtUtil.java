package com.stockmanager.userservice.security;

import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

import javax.crypto.SecretKey;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;

@Component
public class JwtUtil {

    private static final Logger logger = LoggerFactory.getLogger(JwtUtil.class);

    @Value("${jwt.secret}")
    private String secretKey;

    @Value("${jwt.expiration}")
    private long expirationTime;

    private SecretKey key;

    @PostConstruct
    public void init() {
        if (secretKey == null || secretKey.isEmpty()) {
            throw new IllegalStateException("JWT secret non configuré! Définir jwt.secret dans la configuration.");
        }
        if (secretKey.length() < 32) {
            logger.warn("JWT secret est trop court! Utiliser au moins 32 caractères pour HS256.");
        }
        this.key = Keys.hmacShaKeyFor(secretKey.getBytes(StandardCharsets.UTF_8));
        logger.info("JwtUtil initialisé avec succès");
    }

    /**
     * Génère un token JWT avec les rôles de l'utilisateur
     */
    public String generateToken(String username, UserDetails userDetails) {
        if (username == null || username.trim().isEmpty()) {
            return null;
        }

        Map<String, Object> claims = new HashMap<>();

        // Ajouter les rôles/permissions
        String roles = userDetails.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.joining(","));
        claims.put("roles", roles);

        try {
            return Jwts.builder()
                    .setClaims(claims)
                    .setSubject(username)
                    .setIssuedAt(new Date())
                    .setExpiration(new Date(System.currentTimeMillis() + expirationTime))
                    .signWith(key, SignatureAlgorithm.HS256)
                    .compact();
        } catch (Exception e) {
            logger.error("Erreur lors de la construction du JWT:", e);
            return null;
        }
    }

    /**
     * Génère un token JWT simple (sans rôles)
     */
    public String generateToken(String username) {
        if (username == null || username.trim().isEmpty()) {
            return null;
        }

        try {
            return Jwts.builder()
                    .setSubject(username)
                    .setIssuedAt(new Date())
                    .setExpiration(new Date(System.currentTimeMillis() + expirationTime))
                    .signWith(key, SignatureAlgorithm.HS256)
                    .compact();
        } catch (Exception e) {
            logger.error("Erreur lors de la construction du JWT:", e);
            return null;
        }
    }

    private Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public String extractUsername(String token) {
        return extractAllClaims(token).getSubject();
    }

    /**
     * Extrait les rôles du token JWT
     */
    public String extractRoles(String token) {
        Claims claims = extractAllClaims(token);
        return claims.get("roles", String.class);
    }

    public Boolean isTokenExpired(String token) {
        return extractAllClaims(token).getExpiration().before(new Date());
    }

    public Boolean validateToken(String username, UserDetails userDetails, String token) {
        try {
            final String extractedUsername = extractUsername(token);
            final Date expiration = extractAllClaims(token).getExpiration();

            return (extractedUsername.equals(username)
                    && !expiration.before(new Date()));
        } catch (Exception e) {
            logger.error("Erreur lors de la validation du token:", e);
            return false;
        }
    }
}
