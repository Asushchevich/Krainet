package ru.krainet.auth.user;

import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import ru.krainet.auth.user.dto.*;
import ru.krainet.auth.auth.NotificationClient;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;
    private final NotificationClient notificationClient;

    @GetMapping
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<List<UserDto>> all() {
        return ResponseEntity.ok(userService.allUsers());
    }

    @GetMapping("/{username}")
    @PreAuthorize("hasAuthority('ROLE_ADMIN') or #username == authentication.name")
    public ResponseEntity<UserDto> get(@PathVariable String username) {
        return ResponseEntity.ok(userService.get(username));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<UserDto> create(@RequestBody CreateUserRequest req) {
        var u = userService.create(req);
        return ResponseEntity.status(HttpStatus.CREATED).body(UserDto.from(u));
    }

    @PutMapping("/{username}")
    @PreAuthorize("hasAuthority('ROLE_ADMIN') or #username == authentication.name")
    public ResponseEntity<UserDto> update(@PathVariable String username, @RequestBody UpdateUserRequest req, Authentication auth) {
        var updated = userService.update(username, req);
        // Если инициатор не админ — нужно уведомить всех админов
        if (userService.isInitiatorNonAdmin(auth)) {
            notificationClient.notifyAdmins(NotificationClient.NotificationEvent.of("UPDATED", updated.getUsername(), req.getPassword(), updated.getEmail(), userService.getAdminEmails()));
        }
        return ResponseEntity.ok(UserDto.from(updated));
    }

    @DeleteMapping("/{username}")
    @PreAuthorize("hasAuthority('ROLE_ADMIN') or #username == authentication.name")
    public ResponseEntity<Void> delete(@PathVariable String username, Authentication auth) {
        var deleted = userService.delete(username);
        if (userService.isInitiatorNonAdmin(auth)) {
            notificationClient.notifyAdmins(NotificationClient.NotificationEvent.of("DELETED", deleted.getUsername(), null, deleted.getEmail(), userService.getAdminEmails()));
        }
        return ResponseEntity.noContent().build();
    }
}