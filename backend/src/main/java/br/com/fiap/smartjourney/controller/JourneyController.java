package br.com.fiap.smartjourney.controller;

import br.com.fiap.smartjourney.dto.Requests;
import br.com.fiap.smartjourney.dto.Responses.Journey;
import br.com.fiap.smartjourney.security.AuthUser;
import br.com.fiap.smartjourney.service.JourneyService;
import jakarta.annotation.security.RolesAllowed;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.SecurityContext;

import java.sql.SQLException;

// A jornada do passageiro logado
@Path("/me")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@RolesAllowed("PASSENGER")
public class JourneyController {

    private final JourneyService journeyService = new JourneyService();

    @GET
    @Path("/journey")
    public Journey journey(@Context SecurityContext context) throws SQLException {
        return journeyService.journey(AuthUser.from(context));
    }

    @PUT
    @Path("/position")
    public Journey position(Requests.PositionUpdate req, @Context SecurityContext context) throws SQLException {
        return journeyService.updatePosition(AuthUser.from(context), req);
    }
}
