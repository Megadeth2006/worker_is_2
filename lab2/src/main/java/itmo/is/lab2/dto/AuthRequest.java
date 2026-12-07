package itmo.is.lab2.dto;

import itmo.is.lab2.model.UserRole;
import javax.validation.constraints.NotBlank;

public class AuthRequest {
    @NotBlank(message = "Логин обязателен")
    private String username;
    @NotBlank(message = "Пароль обязателен")
    private String password;
    private UserRole role;

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public UserRole getRole() { return role; }
    public void setRole(UserRole role) { this.role = role; }
}