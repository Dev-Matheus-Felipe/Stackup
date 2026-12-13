package com.stackup.backend.service.mail;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.HttpStatus;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.util.HtmlUtils;

import com.stackup.backend.entity.User;
import com.stackup.backend.entity.UserVerification;
import com.stackup.backend.enums.TokenType;
import com.stackup.backend.exception.ApiException;
import com.stackup.backend.repository.UserRepository;
import com.stackup.backend.repository.UserVerificationRepository;
import com.stackup.backend.service.TokenService;
import com.stackup.backend.service.auth.dto.ApiLoginResponse;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import jakarta.transaction.Transactional;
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

    private static final SecureRandom RANDOM = new SecureRandom();

	@Value("${spring.mail.username}")
    private String from;

    public static String generateCode() {
        int code = RANDOM.nextInt(100_000_000);
        return String.format("%08d", code);
    }


	// SEt up the HTML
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

	// send code to the user's email 
	@Transactional
	public String sendCode(User user) {
        String code = generateCode();
		String hash = passwordEncoder.encode(code);

		try {
			log.debug("CREATING A USER_VERIFICATION...");

			// send an email and save a user_verification
            UserVerification verification;
			Optional<UserVerification> existing = userVerificationRepository.findFirstByUserIdOrderByIdDesc(user.getId());

			if (existing.isPresent()) {
				verification = existing.get();
				verification.reset(hash);   // já existe: reseta (UPDATE)
			} else {
				verification = new UserVerification(user, hash); // não existe: cria (INSERT)
			}

			userVerificationRepository.save(verification);

			MimeMessage message = buildEmail(user, code);
            
			log.debug("SENDING EMAIL...");
			mailSender.send(message);

			// return the Code Token
			return tokenService.createCodeToken(user);

		} catch (MailException | MessagingException ex) {
			log.warn("SOMETHING WENT OFF");
			throw new RuntimeException("Failed to send verification email.", ex);
		}
	}

	// ------------------------------------------------------------------------------------------------- //

	// verify code's setMailSender
	@Transactional
	public ApiLoginResponse ValidCode(String code, Long userId){
		User user = userRepository.findById(userId).orElseThrow(() -> {
            throw new ApiException(HttpStatus.NOT_FOUND, "User not found!");
        });

		log.debug("VALIDATING CODE -> SEARCHING USER...");

		UserVerification userVerification = userVerificationRepository.findByUserId(user.getId()).orElseThrow(() -> {
            throw new ApiException(HttpStatus.NOT_FOUND, "User not found!");
        });

		if(userVerification.getAttempts() <= 0){
			log.warn("USER OUT OF ATTEMPTS");
			return new ApiLoginResponse(false, "Your out of attempts, please generate a new code!.", null, null);

		} else if(userVerification.getExpiresAt().isBefore(LocalDateTime.now())){
			log.warn("CODE EXPIRED");

			String token = sendCode(user);
			return new ApiLoginResponse("Code expired, new code's sent.", token, TokenType.PENDING);

		} else if(!passwordEncoder.matches(code, userVerification.getHashCode())){
			log.warn("WRONG CODE");

			userVerification.setAttempts( userVerification.getAttempts() - 1);
			return new ApiLoginResponse(false, "Invalid Code!", null, null);
		}


		log.warn("LOGGED IN SUCCESSFULLY.");

		String token = tokenService.createStackupToken(user);

		user.setEmailVerified(true);
		userVerificationRepository.delete(userVerification);

		return new ApiLoginResponse("Logged sucessfully.", token, TokenType.ACCESS);
	}

}
