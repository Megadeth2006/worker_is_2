package itmo.is.lab2.api;

import itmo.is.lab2.dto.ErrorResponse;
import itmo.is.lab2.exception.AppException;
import itmo.is.lab2.model.AppUser;
import itmo.is.lab2.service.AuthService;

import javax.annotation.Priority;
import javax.inject.Inject;
import javax.ws.rs.Priorities;
import javax.ws.rs.container.ContainerRequestContext;
import javax.ws.rs.container.ContainerRequestFilter;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.Provider;
import java.util.Collections;

@Provider
@Priority(Priorities.AUTHENTICATION)
public class AuthFilter implements ContainerRequestFilter {

    @Inject
    private AuthService authService;

    @Override
    public void filter(ContainerRequestContext ctx) {
        if ("OPTIONS".equalsIgnoreCase(ctx.getMethod())) return;
        String path = ctx.getUriInfo().getPath();
        if (path.startsWith("/")) {
            path = path.substring(1);
        }
        if (path.startsWith("auth/") || path.equals("ping")) return;

        try {
            AppUser user = authService.authenticate(ctx.getHeaderString("Authorization"));
            ctx.setProperty("currentUser", user);
        } catch (AppException e) {
            ctx.abortWith(Response.status(Response.Status.UNAUTHORIZED)
                    .type(MediaType.APPLICATION_JSON)
                    .entity(new ErrorResponse(e.getMessage(), Collections.emptyList()))
                    .build());
        }
    }
}