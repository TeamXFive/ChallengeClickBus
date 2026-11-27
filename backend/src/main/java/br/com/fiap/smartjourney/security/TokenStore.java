package br.com.fiap.smartjourney.security;

import br.com.fiap.smartjourney.model.User;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

// Guarda os tokens de login em memória. Se a API reiniciar, é só fazer login de novo.
public class TokenStore {

    private static final int HOURS_VALID = 8;

    private record Session(User user, LocalDateTime expiresAt) {
    }

    private static final Map<String, Session> sessions = new ConcurrentHashMap<>();

    public static String create(User user) {
        String token = UUID.randomUUID().toString();
        sessions.put(token, new Session(user, LocalDateTime.now().plusHours(HOURS_VALID)));
        return token;
    }

    public static User find(String token) {
        Session session = sessions.get(token);
        if (session == null) {
            return null;
        }
        if (session.expiresAt().isBefore(LocalDateTime.now())) {
            sessions.remove(token);
            return null;
        }
        return session.user();
    }
}
