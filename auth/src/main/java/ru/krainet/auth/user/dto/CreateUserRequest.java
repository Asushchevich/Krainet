package ru.krainet.auth.user.dto;
import lombok.Data;
import ru.krainet.auth.user.Role;
import jakarta.validation.constraints.*;

@Data
public class CreateUserRequest {
    @NotBlank private String username;
    @NotBlank private String password;
    @Email @NotBlank private String email;
    private String firstName;
    private String lastName;
    private Role role;
}
