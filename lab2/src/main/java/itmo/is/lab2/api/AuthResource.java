package itmo.is.lab2.api;

import itmo.is.lab2.dto.AuthRequest;
import itmo.is.lab2.dto.AuthResponse;
import itmo.is.lab2.exception.AppException;
import itmo.is.lab2.model.AppUser;
import itmo.is.lab2.model.UserRole;
import itmo.is.lab2.service.AuthService;
import itmo.is.lab2.service.IsolationConfig;
import itmo.is.lab2.service.IsolationLevel;

import javax.inject.Inject;
import javax.validation.Valid;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response.Status;
import java.util.Map;

@Path("/auth")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class AuthResource {

    @Inject private AuthService authService;
    @Inject private IsolationConfig isolationConfig;

    @POST @Path("/login")
    public AuthResponse login(@Valid AuthRequest req) {
        return authService.login(req);
    }

    @POST @Path("/register")
    public AuthResponse register(@Valid AuthRequest req) {
        return authService.register(req);
    }

    @GET @Path("/isolation")
    public Map<String, String> getIsolation() {
        return Map.of("isolationLevel", isolationConfig.getCurrentLevel().name());
    }

    @POST @Path("/isolation")
    public Map<String, String> setIsolation(
            @QueryParam("level") IsolationLevel level,
            @HeaderParam("Authorization") String authHeader) {
        AppUser user = authService.authenticate(authHeader);
        if (user.getRole() != UserRole.ADMIN) {
            throw new AppException(Status.FORBIDDEN, "Только администратор может менять уровень изоляции");
        }
        if (level == null) {
            throw new AppException(Status.BAD_REQUEST, "Укажите уровень изоляции: READ_COMMITTED, REPEATABLE_READ или SERIALIZABLE");
        }
        isolationConfig.setCurrentLevel(level);
        return Map.of("isolationLevel", isolationConfig.getCurrentLevel().name());
    }
}