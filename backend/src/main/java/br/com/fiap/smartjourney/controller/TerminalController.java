package br.com.fiap.smartjourney.controller;

import br.com.fiap.smartjourney.dto.Responses.TerminalView;
import br.com.fiap.smartjourney.service.TerminalService;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import java.sql.SQLException;

// Planta do terminal com a lotação atual de setores e plataformas (desenha o mapa do app)
@Path("/terminal")
@Produces(MediaType.APPLICATION_JSON)
public class TerminalController {

    private final TerminalService terminalService = new TerminalService();

    @GET
    public TerminalView get() throws SQLException {
        return terminalService.view();
    }
}
