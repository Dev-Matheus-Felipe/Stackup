package com.stackup.backend.service.auth;

import java.util.Map;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.stackup.backend.entity.User;
import com.stackup.backend.repository.UserRepository;
import com.stackup.backend.service.TokenService;
import com.stackup.backend.service.auth.dto.LoginDTO;
import com.stackup.backend.service.auth.dto.RegisterDTO;

@Service 
public class AuthService  {
    private final UserRepository userRepository;
    private final TokenService tokenService;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, TokenService tokenService){
        this.userRepository = userRepository;
        this.tokenService = tokenService;
        this.passwordEncoder = passwordEncoder;
    }

    public ResponseEntity<?> RegisterUser(RegisterDTO user){
        User userDB = userRepository.findByEmail(user.email()).orElse(null);
        
        if(userDB != null){
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "User already exists!"));
        }

        String encryptedPassword = passwordEncoder.encode(user.password());

        String base = user.name().split("\\s+")[0];
        String username = base.substring(0, Math.min(9, base.length())) + "-" + UUID.randomUUID().toString().substring(0, 10);

        try {
            User newUser = userRepository.save( new User(user.name(), username, user.email(), encryptedPassword) );
            String token = tokenService.createToken(newUser);

            return ResponseEntity.ok().body(Map.of("success", true, "token", token, "message", "created sucessfully."));

        } catch (Exception e) {
            e.printStackTrace();

            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("success", false, "message", e.getMessage()));
        }

    }


    public ResponseEntity<?> LoginUser(LoginDTO user){
        User userDB = userRepository.findByEmail(user.email()).orElse(null);

        if(userDB == null || !passwordEncoder.matches(user.password(), userDB.getPassword())){
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("sucess", false, "message", "Invalid credentials!"));
        }

        String token = tokenService.createToken(userDB);

        return ResponseEntity.ok().body(Map.of("success", true, "token", token, "message", "logged sucessfully."));
    }
}
