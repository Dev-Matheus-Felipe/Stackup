package com.stackup.backend.service.mail;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.HttpStatus;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.util.HtmlUtils;

import com.stackup.backend.entity.User;
import com.stackup.backend.entity.UserVerification;
import com.stackup.backend.enums.TokenType;
import com.stackup.backend.exception.ApiException;
import com.stackup.backend.repository.UserRepository;
import com.stackup.backend.repository.UserVerificationRepository;
import com.stackup.backend.service.TokenService;
import com.stackup.backend.service.auth.dto.ApiLoginResponse;
import com.stackup.backend.service.mail.dto.EmailDTO;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;


@Slf4j
@Service
@RequiredArgsConstructor
public class MailService {

	private final JavaMailSender mailSender;
    private final UserVerificationRepository userVerificationRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;
    private final UserRepository userRepository;
	private final TransactionTemplate transactionTemplate;
	private final AsyncMailDispatcher asyncMailDispatcher;

    private static final SecureRandom RANDOM = new SecureRandom();

	@Value("${spring.mail.username}")
    private String from;

    public static String generateCode() {
        int code = RANDOM.nextInt(100_000_000);
        return String.format("%08d", code);
    }


	// Set up the HTML
	private MimeMessage buildEmail(User user, String code) throws MessagingException {
		log.debug("BUILDING EMAIL...");

		MimeMessage message = mailSender.createMimeMessage();
		MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

		helper.setFrom(from);
			helper.setTo(user.getEmail());
			helper.setSubject("Your Verification Code");

		try (InputStream in = new ClassPathResource("templates/verification-code.html").getInputStream()) {

			String html = new String(in.readAllBytes(), StandardCharsets.UTF_8)
				.replace("{{NAME}}", HtmlUtils.htmlEscape(user.getName().split(" ")[0]))
				.replace("{{CODE}}", code);

			helper.setText(html , true);

			return message;

		} catch (IOException e) {
			throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "Could not load email template!");
		}
	}

	// ------------------------------------------------------------------------------------------------- //

	private void verifyCodeGenerations(UserVerification existing) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime unlockAt = existing.getCodeGenerations() >= 3
            ? existing.getGeneratedAt().plusMinutes(30)
            : existing.getGeneratedAt().plusMinutes(1);

        if (now.isBefore(unlockAt)) {
            long remainingMinutes = Math.max(1, Duration.between(now, unlockAt).toMinutes() + 1);
            throw new ApiException(
                HttpStatus.TOO_MANY_REQUESTS,
                "You have requested too fast! Wait " + remainingMinutes + " minute(s) to get another code."
            );
        }
    }

	private void compensateFailedEmail(Long verificationId) {
        try {
            transactionTemplate.executeWithoutResult(status ->
                userVerificationRepository.deleteById(verificationId)
            );
        } catch (Exception cleanupEx) {
            log.error("Failed to clean up UserVerification id={}", verificationId, cleanupEx);
        }
    }

	// ------------------------------------------------------------------------------------------------- //

	private EmailDTO prepareVerification(User user){
		UserVerification existing = userVerificationRepository.findFirstByUserIdOrderByIdDesc(user.getId()).orElse(null);

		if(existing != null){
			verifyCodeGenerations(existing);
		}

		String code = generateCode();
		String hash = passwordEncoder.encode(code);

		log.debug("CREATING A USER_VERIFICATION...");

		// send an email and save a user_verification
		UserVerification verification;

		if (existing != null) {
			verification = existing;
			verification.reset(hash);  
				
		} else {
			verification = new UserVerification(user, hash);
		}

		UserVerification userVerification = userVerificationRepository.save(verification);
			
		return new EmailDTO(user, userVerification.getId(), code, userVerification.getExpiresAt());
	}

	private String deliverCode(EmailDTO emailDTO){
		try {
            MimeMessage message = buildEmail(emailDTO.user(), emailDTO.code());
            log.debug("Sending verification email");
			
            asyncMailDispatcher.sendWithCompensation(message, emailDTO.verificationId());

            return tokenService.createCodeToken(emailDTO.user(), emailDTO.expiresAt());

        } catch (MailException | MessagingException ex) {
            log.error("Failed to send verification email, rolling back verification record", ex);
            compensateFailedEmail(emailDTO.verificationId());

            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to send verification email.");
        }
	}

	// send code to the user's email 
	public String sendCode(User user) {
		EmailDTO emailData = transactionTemplate.execute(status -> prepareVerification(user));
		return deliverCode(emailData);
	}

	// ------------------------------------------------------------------------------------------------- //

	// verify code's setMailSender
	@Transactional(noRollbackFor = ApiException.class)
	public ApiLoginResponse ValidCode(String code, Long userId){
		User user = userRepository.findById(userId).orElseThrow(() -> {
            throw new ApiException(HttpStatus.NOT_FOUND, "User not found!");
        });

		log.debug("VALIDATING CODE -> SEARCHING USER...");

		UserVerification userVerification = userVerificationRepository.findByUserIdForUpdate(user.getId()).orElseThrow(() -> 
			new ApiException(HttpStatus.NOT_FOUND, "Verification code not found."));
    

		if(userVerification.getAttempts() <= 0){
			log.warn("USER OUT OF ATTEMPTS");
			throw new ApiException(HttpStatus.TOO_MANY_REQUESTS, "You are out of attempts, please generate a new code.");
		}
		
		if(userVerification.getExpiresAt().isBefore(LocalDateTime.now())){
			log.warn("CODE EXPIRED");

			String token = sendCode(user);
			return new ApiLoginResponse("Code expired! new code has been sent.", token, TokenType.PENDING);

		}
		
		if(!passwordEncoder.matches(code, userVerification.getHashCode())){
			log.warn("WRONG CODE");

			userVerification.setAttempts( userVerification.getAttempts() - 1);
			throw new ApiException(HttpStatus.BAD_REQUEST, "Invalid Code!");
		}

		log.warn("LOGGED IN SUCCESSFULLY.");
		String token = tokenService.createStackupToken(user);

		user.setEmailVerified(true);
		userVerificationRepository.delete(userVerification);

		return new ApiLoginResponse("Logged sucessfully.", token, TokenType.ACCESS);
	}
}