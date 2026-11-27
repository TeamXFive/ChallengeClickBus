package br.com.fiap.smartjourney.controller;

import br.com.fiap.smartjourney.dto.Requests;
import br.com.fiap.smartjourney.dto.Responses.LoginResponse;
import br.com.fiap.smartjourney.model.User;
import br.com.fiap.smartjourney.security.AuthUser;
import br.com.fiap.smartjourney.service.AuthService;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.SecurityContext;

import java.sql.SQLException;

@Path("/auth")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class AuthController {

    private final AuthService authService = new AuthService();

    @POST
    @Path("/login")
    public LoginResponse login(Requests.Login req) throws SQLException {
        return authService.login(req);
    }

    @GET
    @Path("/me")
    public User me(@Context SecurityContext context) {
        return AuthUser.from(context);
    }
}
