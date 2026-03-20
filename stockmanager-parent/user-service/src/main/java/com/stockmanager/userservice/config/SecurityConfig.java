package com.stockmanager.userservice.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.stockmanager.userservice.security.Authjwtfilter;
import com.stockmanager.userservice.security.SecurityLoggingFilter;
import com.stockmanager.userservice.service.CustomUserService;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final Authjwtfilter authjwtfilter;
    private final CustomUserService customUserDetailsService;
    private final SecurityLoggingFilter securityLoggingFilter;

    // Configuration pour Swagger - désactiver en production
    @Value("${swagger.enabled:true}")
    private boolean swaggerEnabled;

    public SecurityConfig(Authjwtfilter authjwtfilter,
            CustomUserService customUserDetailsService,
            SecurityLoggingFilter securityLoggingFilter) {
        this.authjwtfilter = authjwtfilter;
        this.customUserDetailsService = customUserDetailsService;
        this.securityLoggingFilter = securityLoggingFilter;
    }

    @Bean
    @Order(1)
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(authz -> {
                    // Endpoints publics conditionnels selon l'environnement
                    if (swaggerEnabled) {
                        authz
                                .requestMatchers("/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**", "/v3/api-docs.yaml").permitAll()
                                .requestMatchers("/swagger-resources/**").permitAll();
                    }

                    // Authentification toujours publique
                    authz
                            .requestMatchers("/actuator/health", "/actuator/info").permitAll()
                            .requestMatchers("/api/authenticate").permitAll()
                            // Tout le reste authentifié
                            .anyRequest().authenticated();
                })
                // Ajouter le filtre de logging avant le filtre JWT
                .addFilterBefore(securityLoggingFilter, UsernamePasswordAuthenticationFilter.class)
                .addFilterBefore(authjwtfilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        // Utiliser BCrypt avec un coût de 12 (plus sécurisé)
        return new BCryptPasswordEncoder(12);
    }

    @Bean
    public AuthenticationManager authenticationManager(UserDetailsService userDetailsService,
            PasswordEncoder passwordEncoder) {
        DaoAuthenticationProvider daoAuthenticationProvider = new DaoAuthenticationProvider();
        daoAuthenticationProvider.setUserDetailsService(customUserDetailsService);
        daoAuthenticationProvider.setPasswordEncoder(passwordEncoder);
        return new ProviderManager(daoAuthenticationProvider);
    }
}
