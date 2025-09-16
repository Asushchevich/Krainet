package ru.krainet.auth.user;

import lombok.RequiredArgsConstructor;
import org.slf4j.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import ru.krainet.auth.user.dto.*;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository repo;
    private final PasswordEncoder encoder;
    private static final Logger log = LoggerFactory.getLogger(UserService.class);

    public User register(RegisterRequest req) {
        if (repo.existsById(req.getUsername())) throw new IllegalArgumentException("User exists");
        User u = User.builder()
                .username(req.getUsername())
                .password(encoder.encode(req.getPassword()))
                .email(req.getEmail())
                .firstName(req.getFirstName())
                .lastName(req.getLastName())
                .role(Role.ROLE_USER)
                .build();
        repo.save(u);
        log.info("Registered user {}", u.getUsername());
        return u;
    }

    public List<UserDto> allUsers() {
        return repo.findAll().stream().map(UserDto::from).collect(Collectors.toList());
    }

    public UserDto get(String username) {
        return UserDto.from(repo.findById(username).orElseThrow());
    }

    public User create(CreateUserRequest req) {
        if (repo.existsById(req.getUsername())) throw new IllegalArgumentException("User exists");
        User u = User.builder()
                .username(req.getUsername())
                .password(encoder.encode(req.getPassword()))
                .email(req.getEmail())
                .firstName(req.getFirstName())
                .lastName(req.getLastName())
                .role(req.getRole() == null ? Role.ROLE_USER : req.getRole())
                .build();
        repo.save(u);
        log.info("Created user {}", u.getUsername());
        return u;
    }

    public User update(String username, UpdateUserRequest req) {
        User u = repo.findById(username).orElseThrow();
        if (req.getPassword() != null && !req.getPassword().isBlank()) {
            u.setPassword(encoder.encode(req.getPassword()));
        }
        if (req.getEmail() != null) u.setEmail(req.getEmail());
        if (req.getFirstName() != null) u.setFirstName(req.getFirstName());
        if (req.getLastName() != null) u.setLastName(req.getLastName());
        if (req.getRole() != null) u.setRole(req.getRole());
        repo.save(u);
        log.info("Updated user {}", username);
        return u;
    }

    public User delete(String username) {
        User u = repo.findById(username).orElseThrow();
        repo.delete(u);
        log.info("Deleted user {}", username);
        return u;
    }

    public List<String> getAdminEmails() {
        return repo.findByRole(Role.ROLE_ADMIN).stream().map(User::getEmail).collect(Collectors.toList());
    }

    public boolean isInitiatorNonAdmin(Authentication auth) {
        if (auth == null) return true;
        return auth.getAuthorities().stream().noneMatch(a -> a.getAuthority().equals(Role.ROLE_ADMIN.name()));
    }
}
