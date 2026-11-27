package br.com.fiap.smartjourney.controller;

import br.com.fiap.smartjourney.dto.Requests;
import br.com.fiap.smartjourney.model.Notice;
import br.com.fiap.smartjourney.security.AuthUser;
import br.com.fiap.smartjourney.service.NoticeService;
import jakarta.annotation.security.RolesAllowed;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;

import java.sql.SQLException;
import java.util.List;

// Avisos da operação para os passageiros (por setor, por viagem ou para o terminal todo)
@Path("/notices")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@RolesAllowed("OPERATOR")
public class NoticeController {

    private final NoticeService noticeService = new NoticeService();

    @GET
    public List<Notice> recent() throws SQLException {
        return noticeService.recent();
    }

    @POST
    public Response create(Requests.NewNotice req, @Context SecurityContext context) throws SQLException {
        Notice notice = noticeService.create(req, AuthUser.from(context));
        return Response.status(Response.Status.CREATED).entity(notice).build();
    }

    @DELETE
    @Path("/{id}")
    public Response delete(@PathParam("id") int id) throws SQLException {
        noticeService.delete(id);
        return Response.noContent().build();
    }
}
