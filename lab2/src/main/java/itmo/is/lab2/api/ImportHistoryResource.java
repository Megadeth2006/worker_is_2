package itmo.is.lab2.api;

import itmo.is.lab2.dto.ImportHistoryDto;
import itmo.is.lab2.model.AppUser;
import itmo.is.lab2.service.ImportHistoryService;

import javax.inject.Inject;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.container.ContainerRequestContext;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import java.util.List;

@Path("/import-history")
@Produces(MediaType.APPLICATION_JSON)
public class ImportHistoryResource {

    @Inject
    private ImportHistoryService historyService;

    @GET
    public List<ImportHistoryDto> getHistory(@Context ContainerRequestContext ctx) {
        AppUser user = (AppUser) ctx.getProperty("currentUser");
        return historyService.getHistory(user);
    }
}