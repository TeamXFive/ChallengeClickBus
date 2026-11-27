package br.com.fiap.smartjourney.controller;

import br.com.fiap.smartjourney.dto.Requests;
import br.com.fiap.smartjourney.dto.Responses.FlowResult;
import br.com.fiap.smartjourney.dto.Responses.GateResult;
import br.com.fiap.smartjourney.service.DeviceService;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.sql.SQLException;

// Recebe os eventos dos equipamentos do terminal (catracas, leitores de embarque e contadores).
// Protegido pela chave X-Device-Key (ver AuthFilter).
@Path("/devices")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class DeviceController {

    private final DeviceService deviceService = new DeviceService();

    // Passagem recusada devolve 404/409 com o motivo, para a catraca mostrar ao passageiro
    @POST
    @Path("/gate-events")
    public Response gateEvent(Requests.GateEvent req) throws SQLException {
        GateResult result = deviceService.gateEvent(req);
        int status = result.ok() ? 200 : "NOT_FOUND".equals(result.event()) ? 404 : 409;
        return Response.status(status).entity(result).build();
    }

    @POST
    @Path("/flow-readings")
    public Response flowReading(Requests.FlowReading req) throws SQLException {
        FlowResult result = deviceService.flowReading(req);
        return Response.status(Response.Status.CREATED).entity(result).build();
    }
}
