package ru.krainet.notification.controller;

import lombok.*;
import org.slf4j.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.krainet.notification.service.EmailService;

import java.util.List;

@RestController
@RequestMapping("/api/notify")
@RequiredArgsConstructor
public class NotifyController {
    private final EmailService emailService;
    private static final Logger log = LoggerFactory.getLogger(NotifyController.class);

    @PostMapping("/send")
    public ResponseEntity<Void> send(@RequestBody NotifyRequest req) {
        String subj;
        String action;
        switch (req.getType()) {
            case "CREATED" -> { subj = "Создан пользователь " + req.getUsername(); action = "Создан"; }
            case "UPDATED" -> { subj = "Изменен пользователь " + req.getUsername(); action = "Изменен"; }
            default -> { subj = "Удален пользователь " + req.getUsername(); action = "Удален"; }
        }
        String text = String.format("%s пользователь с именем - %s, паролем - %s и почтой - %s.",
                action, req.getUsername(), req.getPassword() == null ? "null" : req.getPassword(), req.getEmail());
        emailService.sendBulk(req.getAdmins(), subj, text);
        log.info("Notification sent to {}: {}", req.getAdmins(), subj);
        return ResponseEntity.ok().build();
    }

    @Data
    public static class NotifyRequest {
        private String type;
        private String username;
        private String password;
        private String email;
        private List<String> admins;
    }
}