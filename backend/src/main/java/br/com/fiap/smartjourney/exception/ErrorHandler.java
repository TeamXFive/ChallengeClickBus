package br.com.fiap.smartjourney.exception;

import br.com.fiap.smartjourney.dto.Responses.ErrorResponse;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

// Transforma qualquer erro em JSON { status, error }.
// Erros inesperados não mostram detalhes internos (stack trace, SQL) para o cliente.
@Provider
public class ErrorHandler implements ExceptionMapper<Exception> {

    @Override
    public Response toResponse(Exception e) {
        if (e instanceof ApiException api) {
            return build(api.getStatus(), api.getMessage());
        }
        if (e instanceof WebApplicationException web) {
            int status = web.getResponse().getStatus();
            return build(status, status == 403 ? "Acesso negado" : web.getMessage());
        }
        e.printStackTrace();
        return build(500, "Erro interno no servidor");
    }

    private Response build(int status, String message) {
        return Response.status(status)
                .type(MediaType.APPLICATION_JSON)
                .entity(new ErrorResponse(status, message))
                .build();
    }
}
