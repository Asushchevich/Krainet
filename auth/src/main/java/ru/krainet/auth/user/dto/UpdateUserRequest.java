package ru.krainet.auth.user.dto;
import lombok.Data;
import ru.krainet.auth.user.Role;

@Data
public class UpdateUserRequest {
    private String password;
    private String email;
    private String firstName;
    private String lastName;
    private Role role;
}
