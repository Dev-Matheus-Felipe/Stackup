package com.stackup.backend.service.mail;

import java.util.List;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;


import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RequiredArgsConstructor
public class AsyncMailDispatcher {

    private final JavaMailSender mailSender;
    private final StringRedisTemplate redis;

    @Async("mailExecutor")
    public void sendWithCompensation(MimeMessage message, Long userId) {
        try {
            mailSender.send(message);
        } catch (MailException ex) {
            log.error("Falha ao enviar e-mail para userId={}", userId, ex);
            redis.delete(List.of(
                "code_verification:" + userId,
                "code_attempts:" + userId,
                "cooldown:" + userId
            ));
        }
    }
}
