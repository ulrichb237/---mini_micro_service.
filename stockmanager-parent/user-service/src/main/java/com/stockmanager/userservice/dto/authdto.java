package com.stockmanager.userservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Requête d'authentification")
public class authdto {

    @Schema(description = "Nom d'utilisateur", example = "dbuser")
    private String username;

    @Schema(description = "Mot de passe", example = "password")
    private String password;

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }


}

