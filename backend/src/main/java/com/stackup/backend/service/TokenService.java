package com.stackup.backend.service;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.stackup.backend.entity.User;
import com.stackup.backend.exception.ApiException;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

@Service 
public class TokenService {

    @Value("${JWT_TOKEN}")
    private String secret;

    // Create a new Token
    public String createStackupToken(User user){
        SecretKey secretKey = getSecretKey();

        String jws = Jwts.builder()
            .subject(user.getId().toString())
            
            .claim("avatar", user.getAvatar())
            .claim("username", user.getUsername())
            .claim("email_verified", user.getEmailVerified())

            .issuer("Stackup")
            .expiration(new Date(System.currentTimeMillis() + 3600 * 8 * 1000L))
            .issuedAt(new Date())
            .signWith(secretKey)
            .compact();

        return jws;
    }

    public String createCodeToken(User user, LocalDateTime expiration){
         SecretKey secretKey = getSecretKey();

         long expiresAtMillis = expiration
            .atZone(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli();


         String jws = Jwts.builder()
            .subject(user.getId().toString())
            .claim("expiresAt", expiresAtMillis)
            .claim("email_verified", user.getEmailVerified())

            .issuer("Stackup")
            .expiration(new Date(System.currentTimeMillis() + 1800 * 1000L))   
            .issuedAt(new Date())
            .signWith(secretKey)
            .compact();

        return jws;
    }

    // Read Token Clains
    public Claims readTokenClaims(String token){
        SecretKey secretKey = getSecretKey();
       
        try {
            return Jwts.parser()
            .verifyWith(secretKey)
            .build()
            .parseSignedClaims(token)
            .getPayload();

        } catch (Exception e) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Failed to read the token!");
        }
    }

    public Claims validateToken(String token){
        if(token != null && !token.isBlank()){
            Claims claims = readTokenClaims(token);

            return claims.getExpiration().after(new Date()) ? claims : null;
        }

        return null;
    }

    // Get Secret Key
    public SecretKey getSecretKey(){
        return Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret));
    }
}