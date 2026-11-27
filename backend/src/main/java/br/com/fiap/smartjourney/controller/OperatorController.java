package br.com.fiap.smartjourney.controller;

import br.com.fiap.smartjourney.dto.Responses.Dashboard;
import br.com.fiap.smartjourney.service.DashboardService;
import jakarta.annotation.security.RolesAllowed;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import java.sql.SQLException;

@Path("/operator")
@Produces(MediaType.APPLICATION_JSON)
@RolesAllowed("OPERATOR")
public class OperatorController {

    private final DashboardService dashboardService = new DashboardService();

    @GET
    @Path("/dashboard")
    public Dashboard dashboard() throws SQLException {
        return dashboardService.dashboard();
    }
}
