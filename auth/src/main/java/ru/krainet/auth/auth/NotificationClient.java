package ru.krainet.auth.auth;

import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificationClient {
    private static final Logger log = LoggerFactory.getLogger(NotificationClient.class);

    private final WebClient webClient; // Внедряемый бин

    @Value("${notification.url}")
    private String notificationUrl;

    public void notifyAdmins(NotificationEvent event) {
        try {
            webClient.post()
                    .uri(notificationUrl) // Используем инжектированный URL
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(event)
                    .retrieve()
                    .toBodilessEntity()
                    .block();
            log.info("Sent notification event: {}", event.getType());
        } catch (Exception e) {
            log.error("Failed to send notification: {}", e.getMessage());
        }
    }

    @lombok.Data
    @lombok.AllArgsConstructor
    @lombok.NoArgsConstructor
    public static class NotificationEvent {
        private String type;
        private String username;
        private String password;
        private String email;
        private List<String> admins;

        public static NotificationEvent of(String type, String username, String password, String email, List<String> admins) {
            return new NotificationEvent(type, username, password, email, admins);
        }
    }
}