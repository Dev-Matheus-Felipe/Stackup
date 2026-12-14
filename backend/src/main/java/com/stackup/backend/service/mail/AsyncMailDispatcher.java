package com.stackup.backend.service.mail;

import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

import com.stackup.backend.repository.UserVerificationRepository;

import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RequiredArgsConstructor
public class AsyncMailDispatcher {

    private final JavaMailSender mailSender;
    private final UserVerificationRepository userVerificationRepository;
    private final TransactionTemplate transactionTemplate;

    @Async("mailExecutor")
    public void sendWithCompensation(MimeMessage message, Long verificationId) {
        try {
            log.debug("Disparando e-mail em segundo plano (verificationId={})", verificationId);
            mailSender.send(message);

            log.debug("E-mail enviado com sucesso (verificationId={})", verificationId);

        } catch (MailException ex) {
            log.error("Falha no envio assíncrono, removendo verificação id={}", verificationId, ex);
            
            try {
                transactionTemplate.executeWithoutResult(status ->
                    userVerificationRepository.deleteById(verificationId)
                );
            } catch (Exception cleanupEx) {
                log.error("Erro ao limpar UserVerification id={}", verificationId, cleanupEx);
            }
        }
    }
}
