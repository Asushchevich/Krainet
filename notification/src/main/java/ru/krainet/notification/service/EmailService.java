package ru.krainet.notification.service;

import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import org.slf4j.*;
import org.springframework.mail.javamail.*;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EmailService {
    private final JavaMailSender mailSender;
    private static final Logger log = LoggerFactory.getLogger(EmailService.class);

    public void sendBulk(List<String> recipients, String subject, String text) {
        if (recipients == null || recipients.isEmpty()) {
            log.warn("No recipients provided for email: {}", subject);
            return;
        }
        for (String to : recipients) {
            try {
                MimeMessage msg = mailSender.createMimeMessage();
                MimeMessageHelper helper = new MimeMessageHelper(msg, "UTF-8");
                helper.setTo(to);
                helper.setSubject(subject);
                helper.setText(text, false);
                helper.setFrom("no-reply@krainet.local");
                mailSender.send(msg);
                log.info("Email sent to {}", to);
            } catch (Exception e) {
                log.error("Failed to send email to {}: {}", to, e.getMessage());
            }
        }
    }
}