package br.com.fiap.smartjourney.service;

import br.com.fiap.smartjourney.dto.Requests;
import br.com.fiap.smartjourney.dto.Responses.LoginResponse;
import br.com.fiap.smartjourney.exception.ApiException;
import br.com.fiap.smartjourney.model.User;
import br.com.fiap.smartjourney.repository.UserRepository;
import br.com.fiap.smartjourney.security.PasswordHasher;
import br.com.fiap.smartjourney.security.TokenStore;

import java.sql.SQLException;

// Os passageiros vêm da base da ClickBus (quem comprou a passagem); não há cadastro pelo app no MVP
public class AuthService {

    private final UserRepository userRepository = new UserRepository();

    public LoginResponse login(Requests.Login req) throws SQLException {
        if (req == null || req.email == null || req.password == null) {
            throw ApiException.badRequest("Informe email e senha");
        }
        User user = userRepository.findByEmail(req.email.trim().toLowerCase());
        // Mesma mensagem para email ou senha errados: não revela quais emails existem
        if (user == null || !PasswordHasher.matches(req.password, user.passwordHash())) {
            throw new ApiException(401, "Email ou senha inválidos");
        }
        return new LoginResponse(TokenStore.create(user), user);
    }
}
