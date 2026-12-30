package com.stackup.backend.service.auth;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.HexFormat;
import java.util.List;
import java.util.UUID;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.stackup.backend.entity.RefreshToken;
import com.stackup.backend.entity.User;
import com.stackup.backend.enums.TokenType;
import com.stackup.backend.exception.DuplicateResourceException;
import com.stackup.backend.exception.ResourceNotFoundException;
import com.stackup.backend.exception.UnauthorizedResourceException;
import com.stackup.backend.repository.RefreshTokenRepository;
import com.stackup.backend.repository.UserRepository;
import com.stackup.backend.service.auth.dto.ApiLoginResponse;
import com.stackup.backend.service.auth.dto.LoginDTO;
import com.stackup.backend.service.auth.dto.RefreshTokenType;
import com.stackup.backend.service.auth.dto.RegisterDTO;
import com.stackup.backend.service.mail.MailService;
import com.stackup.backend.service.token.TokenService;

import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service 
public class AuthService  {

    private final UserRepository userRepository;
    
    private final PasswordEncoder passwordEncoder;

    private final RefreshTokenRepository refreshTokenRepository;
    private final TokenService tokenService;
    
    private final MailService mailService;
    private final StringRedisTemplate redis;

    public AuthService(
        UserRepository userRepository, 
        PasswordEncoder passwordEncoder, 

        RefreshTokenRepository refreshTokenRepository,

        TokenService tokenService,
        MailService mailService, StringRedisTemplate redis
    ){
        this.userRepository = userRepository;

        this.passwordEncoder = passwordEncoder;

        this.refreshTokenRepository = refreshTokenRepository;
        this.tokenService = tokenService;
        
        this.mailService = mailService;
        this.redis = redis;
    }

    public String hashToken(String token) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);

        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 not available");
        }
    }

    @Transactional
    public ApiLoginResponse RegisterUser(RegisterDTO user){
        User userDB = userRepository.findByEmail(user.email()).orElse(null);
        log.info("VERIFYING...");
        
        // already exists an user with this email
        if(userDB != null){
            log.info("CONFLICT -> USER ALREADY EXISTS.");
            
            // is a valid user or already have a pending registration ?
            if(Boolean.TRUE.equals(userDB.getEmailVerified())){
                throw new DuplicateResourceException("Email is already registered.");
            }

            if(redis.hasKey("code_verification:" + userDB.getId())){
                throw new DuplicateResourceException("You already have a pending registration.");
            } 
            
            log.info("INICIATING ANOTHER CODE FLOW...");
            String access_token = mailService.sendCode(userDB);

            log.info("CODE SENT.");
            return new ApiLoginResponse("New code sent.", access_token, TokenType.PENDING);
        }
        
        log.info("VERIFIED SUCESSFULLY.");
        String encryptedPassword = passwordEncoder.encode(user.password());
        
        //creating an initial nickname for the user
        
        String base = user.name().split("\\s+")[0];
        String username = base.substring(0, Math.min(9, base.length())) + "-" + UUID.randomUUID().toString().substring(0, 10);
        
        User newUser = userRepository.save( new User(user.name(), username, user.email(), encryptedPassword));
        
        log.info("INICIATING CODE FLOW...");
        String access_token = mailService.sendCode(newUser);
        
        
        log.info("CODE SENT.");
        return new ApiLoginResponse("Code sent.", access_token, TokenType.PENDING);
    }
        
        
    @Transactional
    public ApiLoginResponse VerifyUserCode(String code, Long userId){
        User user = userRepository.findById(userId).orElseThrow(() -> {
            throw new ResourceNotFoundException("User not found.");
        });
        
        ApiLoginResponse res = mailService.ValidCode(code, user);
    
        String tokenHash = UUID.randomUUID().toString();
        tokenHash = hashToken(tokenHash);

        refreshTokenRepository.save(new RefreshToken (
            tokenHash,
            user,
            Instant.now().plusSeconds(60L*60*24)
        ));

        return ApiLoginResponse.from(res, tokenHash);
    }
        
    public ApiLoginResponse getNewCode(User user){
        if(Boolean.TRUE.equals(user.getEmailVerified())){
            throw new DuplicateResourceException("Email is already registered.");
        }

        log.info("INICIATING ANOTHER CODE FLOW...");
        String access_token = mailService.sendCode(user);
    
        log.info("CODE SENT.");
        return new ApiLoginResponse("New code sent.", access_token, TokenType.PENDING);
    }
        
    @Transactional
    public ApiLoginResponse LoginUser(LoginDTO user){
        User userDB = userRepository.findByEmail(user.email()).orElse(null);
        
        if(userDB == null || !passwordEncoder.matches(user.password(), userDB.getPassword())){
            throw new UnauthorizedResourceException("Invalid email or password.");
        }

        // email not verified then generates a new code and returns to the frontend
        if(Boolean.FALSE.equals(userDB.getEmailVerified())){            
            if(Boolean.TRUE.equals(redis.hasKey("code_verification:"+ userDB.getId()))){
                throw new DuplicateResourceException("You already have a pending code.");
            }

            String access_token = mailService.sendCode(userDB);
            return new ApiLoginResponse("Email not verified.", access_token, TokenType.PENDING);
        }


        Long expiration = user.rememberMe() ? 60L*60*24*7 : 60L*60*24;

        String tokenHash = UUID.randomUUID().toString();
        tokenHash = hashToken(tokenHash);

        int MAX_SESSIONS = 5;
        
        refreshTokenRepository.deleteExpiredUsers(userDB.getId(), Instant.now());
        List<RefreshToken> activeTokens = refreshTokenRepository.findByUserIdOrderByCreatedAtAsc(userDB.getId());
        
        if(activeTokens.size() >= MAX_SESSIONS){
            int amount = activeTokens.size() - MAX_SESSIONS + 1;
            refreshTokenRepository.deleteAll(activeTokens.subList(0, amount));
        }

        refreshTokenRepository.save(new RefreshToken (
            tokenHash,
            userDB,
            Instant.now().plusSeconds(expiration)
        ));


        String access_token = tokenService.createAcessToken(userDB);

        return new ApiLoginResponse("Logged sucessfully.", access_token, TokenType.ACCESS, tokenHash);
    }

    public RefreshTokenType getAnotherAcesstoken(String tokenHash){
        RefreshToken refreshToken = refreshTokenRepository.findByTokenHash(tokenHash).orElseThrow(() -> 
            new ResourceNotFoundException("Token not found")
        );

        if(refreshToken.getExpiresAt().isBefore(Instant.now())){
            refreshTokenRepository.delete(refreshToken);
            throw new UnauthorizedResourceException("Token has expired.");

        }

        String access_token = tokenService.createAcessToken(refreshToken.getUser());
        return new RefreshTokenType(access_token, true);
    }
}