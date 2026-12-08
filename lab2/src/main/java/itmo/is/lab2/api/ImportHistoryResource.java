package itmo.is.lab2.api;

import itmo.is.lab2.dto.ImportHistoryDto;
import itmo.is.lab2.model.AppUser;
import itmo.is.lab2.service.AuthService;
import itmo.is.lab2.service.ImportHistoryService;

import javax.inject.Inject;
import javax.ws.rs.GET;
import javax.ws.rs.HeaderParam;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import java.util.List;

@Path("/import-history")
@Produces(MediaType.APPLICATION_JSON)
public class ImportHistoryResource {

    @Inject private ImportHistoryService historyService;
    @Inject private AuthService authService;

    @GET
    public List<ImportHistoryDto> getHistory(@HeaderParam("Authorization") String authHeader) {
        AppUser user = authService.authenticate(authHeader);
        return historyService.getHistory(user);
    }
}