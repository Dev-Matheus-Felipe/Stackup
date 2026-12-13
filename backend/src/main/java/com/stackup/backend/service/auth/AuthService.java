package com.stackup.backend.service.auth;

import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.stackup.backend.entity.User;
import com.stackup.backend.entity.UserVerification;
import com.stackup.backend.enums.TokenType;
import com.stackup.backend.exception.ApiException;
import com.stackup.backend.repository.UserRepository;
import com.stackup.backend.repository.UserVerificationRepository;
import com.stackup.backend.service.TokenService;
import com.stackup.backend.service.auth.dto.ApiLoginResponse;
import com.stackup.backend.service.auth.dto.LoginDTO;
import com.stackup.backend.service.auth.dto.RegisterDTO;
import com.stackup.backend.service.mail.MailService;

import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;

@Service 
@Slf4j
public class AuthService  {

    private final UserVerificationRepository userVerificationRepository;
    private final UserRepository userRepository;
    
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;
    
    private final MailService mailService;

    public AuthService(
        UserRepository userRepository, 
        PasswordEncoder passwordEncoder, 
        TokenService tokenService,
        MailService mailService, 
        UserVerificationRepository userVerificationRepository
    ){
        this.userVerificationRepository = userVerificationRepository;
        this.userRepository = userRepository;

        this.passwordEncoder = passwordEncoder;
        this.tokenService = tokenService;
        
        this.mailService = mailService;
    }

    @Transactional
    public ApiLoginResponse RegisterUser(RegisterDTO user){
        User userDB = userRepository.findByEmail(user.email()).orElse(null);

        // an user with this email
        if(userDB != null){
            
            // there is not a valid user
            if(!userDB.getEmailVerified()){
                log.warn("USER ALREADY EXISTS AND HAS NO EMAIL VERIFIED");

                UserVerification userVerification = userVerificationRepository.findById(userDB.getId()).orElseThrow(() -> {
                    throw new ApiException(HttpStatus.NOT_FOUND, "User not found!");
                });

                // code not expired
                if(userVerification.getExpiresAt().isAfter(LocalDateTime.now()) && userVerification.getAttempts() > 0){
                    throw new ApiException(HttpStatus.CONFLICT, "You already have a pending registration!");
                } 
            }

            log.warn("USER ALREADY EXISTS AND HAS EMAIL VERIFIED ");

            // send another code
            String token = mailService.sendCode(userDB);
            return new ApiLoginResponse("New code sent.", token, TokenType.PENDING);
        }

        log.debug("CREATING USER...");
        String encryptedPassword = passwordEncoder.encode(user.password());

        //creating a initial nickname for the user

        String base = user.name().split("\\s+")[0];
        String username = base.substring(0, Math.min(9, base.length())) + "-" + UUID.randomUUID().toString().substring(0, 10);

        try {
            log.debug("SENDING CODE...");
            User newUser = userRepository.save( new User(user.name(), username, user.email(), encryptedPassword) );
            
            String token = mailService.sendCode(newUser);
            return new ApiLoginResponse("Code sent", token, TokenType.PENDING);

        } catch (Exception e) {
            log.warn("COULDN'T SEND THE CODE");
            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "Something went wrong, please try again later!");
        }
    }

    // ------------------------------------------------------------------------------------------------- //

    public ApiLoginResponse VerifyUserCode(String code, Long userId){
        return mailService.ValidCode(code, userId);
    }

    // ------------------------------------------------------------------------------------------------- //

    public ApiLoginResponse LoginUser(LoginDTO user){
        User userDB = userRepository.findByEmail(user.email()).orElse(null);
        String token =  "";

        if(userDB == null || !passwordEncoder.matches(user.password(), userDB.getPassword())){
            log.warn("INVALID CREDENTIALS");
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Invalid Credentials");
        
        }

        // email not verified then generates a new code and returns to the frontend
        if(!userDB.getEmailVerified()){
            UserVerification userVerification = userVerificationRepository.findById(userDB.getId()).orElse(null);

            Boolean generateCode = userVerification == null || userVerification.getExpiresAt().isBefore(LocalDateTime.now());
       
            token = generateCode 
                ? mailService.sendCode(userDB)
                : tokenService.createCodeToken(userDB);

            log.debug("SENDING CODE...");
            return new ApiLoginResponse("Email not verified!", token, TokenType.PENDING);
            
        }

        log.debug("LOOGED IN");
        token = tokenService.createStackupToken(userDB);
        return new ApiLoginResponse("Logged sucessfully.", token, TokenType.ACCESS);
    }
}