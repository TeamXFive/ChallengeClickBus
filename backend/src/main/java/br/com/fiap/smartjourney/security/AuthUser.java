package br.com.fiap.smartjourney.security;

import br.com.fiap.smartjourney.model.User;

import jakarta.ws.rs.core.SecurityContext;

import java.security.Principal;

public record AuthUser(User user) implements Principal {

    // Usuário logado da requisição atual (preenchido pelo AuthFilter)
    public static User from(SecurityContext context) {
        return ((AuthUser) context.getUserPrincipal()).user();
    }

    @Override
    public String getName() {
        return user.email();
    }
}
