package com.stackup.backend.service.token;

import java.time.Instant;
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

    @Value("${JWT_ACCESS_TOKEN}")
    private String accessKey;

    @Value("${JWT_REFRESH_TOKEN}")
    private String refreshKey;

    // Create a new Token
    public String createAcessToken(User user){
        SecretKey key = getSecretKey(accessKey);

        String jws = Jwts.builder()
            .subject(user.getId().toString())
            
            .claim("avatar", user.getAvatar())
            .claim("username", user.getUsername())
            .claim("email_verified", user.getEmailVerified())
            .claim("tokenType", "ACCESS")

            .issuer("Stackup")
            .expiration(Date.from(Instant.now().plusSeconds(60*15)))
            .issuedAt(new Date())
            .signWith(key)
            .compact();

        return jws;
    }

    public String createCodeToken(User user){
         SecretKey key = getSecretKey(accessKey);

         Instant expiration = Instant.now().plusSeconds(60*10);

         String jws = Jwts.builder()
            .subject(user.getId().toString())
            .claim("email_verified", user.getEmailVerified())
            .claim("tokenType", "PENDING")
            .claim("codeExp", Instant.now().plusSeconds(180).getEpochSecond())
            .issuer("Stackup")
            .expiration(Date.from(expiration))   
            .issuedAt(new Date())
            .signWith(key)
            .compact();

        return jws;
    }

    // Read Token Clains
    public Claims readTokenClaims(String token, String keyName){
        SecretKey key = getSecretKey(keyName);
       
        try {
            return Jwts.parser()
            .verifyWith(key)
            .build()
            .parseSignedClaims(token)
            .getPayload();

        } catch (Exception e) {
            throw new RuntimeException("Failed to read the token!");
        }
    }

    public Claims validateToken(String token, String keyName){
        if(token != null && !token.isBlank()){
            Claims claims = readTokenClaims(token, keyName);

            return claims.getExpiration().after(new Date()) ? claims : null;
        }

        return null;
    }

    // Get Secret Key
    public SecretKey getSecretKey(String secret){
        return Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret));
    }
}