package com.stackup.backend.service.mail;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.time.Duration;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.util.HtmlUtils;

import com.stackup.backend.entity.User;
import com.stackup.backend.enums.TokenType;
import com.stackup.backend.exception.ApiException;
import com.stackup.backend.exception.TooManyRequestsException;
import com.stackup.backend.exception.UnauthorizedResourceException;
import com.stackup.backend.service.auth.dto.ApiLoginResponse;
import com.stackup.backend.service.mail.dto.UserMailInfo;
import com.stackup.backend.service.token.TokenService;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class MailService {
	private final Integer MAX_ATTEMPTS = 3;

	private final TransactionTemplate transactionTemplate;
	private final AsyncMailDispatcher asyncMailDispatcher;
    private final PasswordEncoder passwordEncoder;
	private final JavaMailSender mailSender;
    private final TokenService tokenService;
	private final StringRedisTemplate redis;

	private static String codeKey(Long userId)     { return "code_verification:" + userId; }
	private static String attemptsKey(Long userId) { return "code_attempts:" + userId; }
	private static String cooldownKey(Long userId) { return "cooldown:" + userId; }

    private static final SecureRandom RANDOM = new SecureRandom();

	@Value("${spring.mail.username}")
    private String from;

    public static String generateCode() {
        int code = RANDOM.nextInt(100_000_000);
        return String.format("%08d", code);
    }


	// Set up the HTML
	private MimeMessage buildEmail(User user, String code) throws MessagingException {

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
			throw new RuntimeException("Could not load email template.");
		}
	}


	private void compensateFailedEmail(Long userId) {
        try {
            redis.delete( List.of(
				codeKey(userId), 
				attemptsKey(userId),
				cooldownKey(userId)
			));

        } catch (Exception cleanupEx) {
			log.error("Falha ao limpar chaves de verificação no Redis para userId={}", userId, cleanupEx);
		}
    }

	private UserMailInfo prepareVerification(User user){
		Boolean allowed = redis.opsForValue().setIfAbsent(cooldownKey(user.getId()), "1", Duration.ofMinutes(1));
		log.info("PREPARING...");
		
		// case the user is trying to request too many codes, it goes before sending the actually code
		if(Boolean.FALSE.equals(allowed)){
			throw new TooManyRequestsException(
				"You are requesting too many codes, wait a few minutes and try again."
			);
		}

		String code = generateCode();
		String hash = passwordEncoder.encode(code);	

		redis.opsForValue().set(codeKey(user.getId()), hash, Duration.ofMinutes(3));
		redis.opsForValue().setIfAbsent(attemptsKey(user.getId()), "0", Duration.ofMinutes(10));

		return new UserMailInfo(user, code);
	}

	private String deliverCode(UserMailInfo emailDTO){
		log.info("SENDING THE CODE...");

		try {
            MimeMessage message = buildEmail(emailDTO.user(), emailDTO.code());
			
			// sending the code 
            asyncMailDispatcher.sendWithCompensation(message, emailDTO.user().getId());

			// return the temporary token created
            return tokenService.createCodeToken(emailDTO.user());

        } catch (MailException | MessagingException ex) {
            compensateFailedEmail(emailDTO.user().getId());

            throw new RuntimeException(
				"Failed to send email, please try again later."
			);
        }
	}

	// main function for registering an user. Responsable for sending emails
	public String sendCode(User user) {
		UserMailInfo emailData = transactionTemplate.execute(status -> prepareVerification(user));
		return deliverCode(emailData);
	}


	// verify code's setMailSender
	@Transactional(noRollbackFor = ApiException.class)
	public ApiLoginResponse ValidCode(String code, User user){

		log.info("VALIDATING THE CODE...");
		Long userId = user.getId();

		String hasCode = redis.opsForValue().get(codeKey(userId));
		String attempts = redis.opsForValue().get(attemptsKey(userId));

		if(attempts != null && Integer.parseInt(attempts) >= MAX_ATTEMPTS){
			throw new TooManyRequestsException(
				"You are out of attempts, please wait a few minutes to generate another code."
			);
		}
		
		if(hasCode == null){
			throw new UnauthorizedResourceException("Code expired! try generating another one.");

		}
		
		if (!passwordEncoder.matches(code, hasCode)) {
			Long currentAttempts = redis.opsForValue().increment(attemptsKey(userId));

			if (currentAttempts != null && currentAttempts == 1) {
				redis.expire(attemptsKey(userId), Duration.ofMinutes(5));
			}

			throw new UnauthorizedResourceException("Invalid Code.");
		}

		String access_token = tokenService.createAcessToken(user);

		user.setEmailVerified(true);

		redis.delete( List.of(
			codeKey(userId), 
			attemptsKey(userId),
			cooldownKey(userId)
		));

		log.info("CODE VALIDATED");

		return new ApiLoginResponse("Logged sucessfully.", access_token, TokenType.ACCESS);
	}
}