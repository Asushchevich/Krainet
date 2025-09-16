package ru.krainet.auth.auth;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import ru.krainet.auth.security.JwtUtil;
import ru.krainet.auth.user.UserService;
import ru.krainet.auth.user.dto.*;

import java.util.List;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final UserService userService;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest req) {
        var u = userService.register(req);
        return ResponseEntity.status(HttpStatus.CREATED).body(UserDto.from(u));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest req) {
        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(req.getUsername(), req.getPassword()));

        List<String> roles = auth.getAuthorities().stream()
                .map(a -> a.getAuthority())
                .toList();
        String token = jwtUtil.generateToken(req.getUsername(), roles);
        return ResponseEntity.ok().body(new TokenResponse(token));
    }

    record TokenResponse(String token) {}
}
