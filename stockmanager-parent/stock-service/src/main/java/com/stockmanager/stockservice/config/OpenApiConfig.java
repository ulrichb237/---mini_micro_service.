package com.stockmanager.stockservice.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
    info = @Info(
        title = "Stock Manager API",
        version = "1.0",
        description = "API pour la gestion de stock : produits, fournisseurs et authentification JWT"
    ),
    tags = {
        @Tag(name = "Authentification", description = "Endpoints d'authentification"),
        @Tag(name = "Produits", description = "Gestion des produits"),
        @Tag(name = "Fournisseurs", description = "Gestion des fournisseurs")
    }
)
@SecurityScheme(
    name = "bearerAuth",
    type = SecuritySchemeType.HTTP,
    scheme = "bearer",
    bearerFormat = "JWT"
)
public class OpenApiConfig {
}