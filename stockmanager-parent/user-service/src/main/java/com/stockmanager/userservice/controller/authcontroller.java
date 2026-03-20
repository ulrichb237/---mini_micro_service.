package com.stockmanager.userservice.controller;

import java.util.HashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.stockmanager.userservice.dto.authdto;
import com.stockmanager.userservice.security.JwtUtil;
import com.stockmanager.userservice.security.SecurityLoggingFilter;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;

@RequestMapping("/api/")
@RestController
@Tag(name = "Authentification", description = "Endpoints pour l'authentification et génération de tokens JWT")

public class authcontroller {

    private static final Logger logger = LoggerFactory.getLogger(authcontroller.class);

    private final AuthenticationManager authenticationManager;
    private final UserDetailsService userDetailsService;
    private final JwtUtil jwtUtil;

    public authcontroller(AuthenticationManager authenticationManager, UserDetailsService userDetailsService, JwtUtil jwtUtil) {
        this.authenticationManager = authenticationManager;
        this.userDetailsService = userDetailsService;
        this.jwtUtil = jwtUtil;
    }

    @Operation(summary = "Authentifier un utilisateur", description = "Vérifie les credentials et retourne un token JWT si réussi")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Authentification réussie", content = @Content(mediaType = "application/json", schema = @Schema(example = "{\"token\":\"jwt-token-here\",\"username\":\"user\",\"roles\":\"ROLE_USER\"}"))),
        @ApiResponse(responseCode = "400", description = "Requête invalide", content = @Content),
        @ApiResponse(responseCode = "401", description = "Identifiants invalides", content = @Content)
    })
    @PostMapping("/authenticate")
    public ResponseEntity<?> authenticate(@RequestBody authdto authrequest, HttpServletRequest request) {
        if (authrequest == null || authrequest.getUsername() == null || authrequest.getPassword() == null) {
            return ResponseEntity.badRequest().body("Requête invalide : nom d'utilisateur et mot de passe requis");
        }

        String ip = getClientIp(request);

        try {
            // 1. Tente l'authentification
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(authrequest.getUsername(), authrequest.getPassword())
            );

            // 2. L'authentification a réussi - charger les détails utilisateur pour avoir les rôles
            UserDetails userDetails = userDetailsService.loadUserByUsername(authrequest.getUsername());

            // 3. Génération du JWT avec les rôles
            final String jwt = jwtUtil.generateToken(authrequest.getUsername(), userDetails);

            // 4. Créer une réponse JSON avec le token et les informations utilisateur
            Map<String, String> response = new HashMap<>();
            response.put("token", jwt);
            response.put("username", authrequest.getUsername());
            response.put("roles", userDetails.getAuthorities().toString());

            // Log de succès
            SecurityLoggingFilter.logAuthenticationSuccess(authrequest.getUsername(), ip);
            logger.info("Authentification réussie pour l'utilisateur: {} depuis {}", authrequest.getUsername(), ip);

            // 5. Retourne 200 OK avec le token.
            return ResponseEntity.ok(response);

        } catch (AuthenticationException e) {
            // 6. L'authentification a échoué.

            // Log d'échec
            SecurityLoggingFilter.logAuthenticationFailure(authrequest.getUsername(), ip, e.getMessage());
            logger.warn("Échec d'authentification pour l'utilisateur: {} depuis {} - Raison: {}",
                    authrequest.getUsername(), ip, e.getMessage());

            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Identifiants invalides");
        }
    }

    private String getClientIp(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
