package ru.krainet.auth.user.dto;
import lombok.*;
import ru.krainet.auth.user.User;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserDto {
    private String username;
    private String email;
    private String firstName;
    private String lastName;
    private String role;

    public static UserDto from(User u) {
        return new UserDto(u.getUsername(), u.getEmail(), u.getFirstName(), u.getLastName(), u.getRole().name());
    }
}
