package br.com.fiap.smartjourney.service;

import br.com.fiap.smartjourney.exception.ApiException;

import java.util.List;

// Validação de entrada usada pelos services. Erros viram resposta 400 com a mensagem.
public class Validation {

    public static String requireText(String value, String field, int min, int max) {
        if (value == null || value.isBlank()) {
            throw ApiException.badRequest("O campo " + field + " é obrigatório");
        }
        String text = value.trim();
        if (text.length() < min || text.length() > max) {
            throw ApiException.badRequest("O campo " + field + " deve ter entre " + min + " e " + max + " caracteres");
        }
        // Bloqueia tags HTML para evitar XSS quando o texto for exibido em alguma tela
        if (text.contains("<") || text.contains(">")) {
            throw ApiException.badRequest("O campo " + field + " não pode conter os caracteres < ou >");
        }
        return text;
    }

    public static String requireEmail(String email) {
        String text = requireText(email, "email", 5, 120).toLowerCase();
        if (!text.matches("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$")) {
            throw ApiException.badRequest("Email inválido");
        }
        return text;
    }

    public static String requireOneOf(String value, String field, List<String> options) {
        if (value == null || !options.contains(value)) {
            throw ApiException.badRequest("O campo " + field + " deve ser um destes: " + String.join(", ", options));
        }
        return value;
    }

    public static <T> T requireNotNull(T value, String field) {
        if (value == null) {
            throw ApiException.badRequest("O campo " + field + " é obrigatório");
        }
        return value;
    }
}
