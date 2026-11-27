package br.com.fiap.smartjourney.model;

import jakarta.json.bind.annotation.JsonbTransient;

public record User(int id, String name, String email, @JsonbTransient String passwordHash, String role) {

    public boolean isOperator() {
        return "OPERATOR".equals(role);
    }
}
