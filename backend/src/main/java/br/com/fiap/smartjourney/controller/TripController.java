package br.com.fiap.smartjourney.controller;

import br.com.fiap.smartjourney.dto.Requests;
import br.com.fiap.smartjourney.dto.Responses.TripView;
import br.com.fiap.smartjourney.security.AuthUser;
import br.com.fiap.smartjourney.service.TripService;
import jakarta.annotation.security.RolesAllowed;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.SecurityContext;

import java.sql.SQLException;
import java.util.List;

@Path("/trips")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class TripController {

    private final TripService tripService = new TripService();

    @GET
    public List<TripView> upcoming() throws SQLException {
        return tripService.upcoming();
    }

    @PUT
    @Path("/{id}")
    @RolesAllowed("OPERATOR")
    public TripView update(@PathParam("id") int id, Requests.TripUpdate req,
                           @Context SecurityContext context) throws SQLException {
        return tripService.update(id, req, AuthUser.from(context));
    }
}
