package br.com.fiap.smartjourney.security;

import br.com.fiap.smartjourney.dto.Responses.ErrorResponse;
import br.com.fiap.smartjourney.model.User;
import jakarta.annotation.Priority;
import jakarta.ws.rs.Priorities;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;
import jakarta.ws.rs.ext.Provider;

import java.security.Principal;

// Roda antes de todo endpoint e decide se a requisição pode seguir
@Provider
@Priority(Priorities.AUTHENTICATION)
public class AuthFilter implements ContainerRequestFilter {

    public static final String DEVICE_KEY =
            System.getenv().getOrDefault("DEVICE_KEY", "smartjourney-device-2026");

    @Override
    public void filter(ContainerRequestContext request) {
        String path = request.getUriInfo().getPath();
        String method = request.getMethod();

        if (method.equals("OPTIONS") || path.startsWith("auth/login")) {
            return;
        }
        // Catracas, leitores de embarque e contadores não fazem login: usam uma chave própria do dispositivo
        if (method.equals("POST") && path.startsWith("devices/")) {
            if (!DEVICE_KEY.equals(request.getHeaderString("X-Device-Key"))) {
                abort(request, "Chave do dispositivo inválida");
            }
            return;
        }

        String header = request.getHeaderString("Authorization");
        if (header == null || !header.startsWith("Bearer ")) {
            abort(request, "Faça login para continuar");
            return;
        }
        User user = TokenStore.find(header.substring(7));
        if (user == null) {
            abort(request, "Sessão expirada, faça login novamente");
            return;
        }
        request.setSecurityContext(new UserContext(user, request.getSecurityContext().isSecure()));
    }

    private void abort(ContainerRequestContext request, String message) {
        request.abortWith(Response.status(401)
                .type(MediaType.APPLICATION_JSON)
                .entity(new ErrorResponse(401, message))
                .build());
    }

    private record UserContext(User user, boolean secure) implements SecurityContext {

        @Override
        public Principal getUserPrincipal() {
            return new AuthUser(user);
        }

        @Override
        public boolean isUserInRole(String role) {
            return user.role().equals(role);
        }

        @Override
        public boolean isSecure() {
            return secure;
        }

        @Override
        public String getAuthenticationScheme() {
            return "Bearer";
        }
    }
}
