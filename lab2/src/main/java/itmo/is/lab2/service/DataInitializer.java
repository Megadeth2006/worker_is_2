package itmo.is.lab2.service;

import itmo.is.lab2.model.UserRole;
import javax.annotation.PostConstruct;
import javax.ejb.Singleton;
import javax.ejb.Startup;
import javax.inject.Inject;

@Singleton
@Startup
public class DataInitializer {
    @Inject
    private AuthService authService;

    @PostConstruct
    public void init() {
        authService.ensureDefaultUser("admin", "admin", UserRole.ADMIN);
        authService.ensureDefaultUser("admin2", "admin2", UserRole.ADMIN);
        authService.ensureDefaultUser("user", "user", UserRole.USER);
    }
}