package com.stackup.backend.service;

import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.stackup.backend.entity.User;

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
            .expiration(new Date(System.currentTimeMillis() + 3500 * 1000L))   
            .issuedAt(new Date())
            .signWith(secretKey)
            .compact();

        return jws;
    }

    public String createCodeToken(User user){
         SecretKey secretKey = getSecretKey();

         String jws = Jwts.builder()
            .subject(user.getId().toString())
            
            .claim("email_verified", user.getEmailVerified())

            .issuer("Stackup")
            .expiration(new Date(System.currentTimeMillis() + 60 * 1000L * 3))   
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
            return null;
        }
    }

    // Get Secret Key

    public SecretKey getSecretKey(){
        return Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret));
    }
}
