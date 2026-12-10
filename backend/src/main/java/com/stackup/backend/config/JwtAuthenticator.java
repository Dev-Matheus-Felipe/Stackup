package com.stackup.backend.config;

import java.io.IOException;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.stackup.backend.entity.AuthUser;
import com.stackup.backend.repository.UserRepository;
import com.stackup.backend.service.TokenService;

import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;


@Component
public class JwtAuthenticator extends OncePerRequestFilter {

    private final TokenService tokenService;
    private final UserRepository userRepository;

    public JwtAuthenticator(TokenService tokenService, UserRepository userRepository){
        this.tokenService = tokenService;
        this.userRepository = userRepository;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
    
		String header = request.getHeader("Authorization"); 

        if(header != null && header.startsWith("Bearer ")){
            Claims claims = tokenService.readTokenClaims( header.substring(7));
            
            if(claims != null){
                userRepository.findById(Long.parseLong(claims.getSubject())).ifPresent(user -> {
                    SecurityContext context = SecurityContextHolder.createEmptyContext();
                    UserDetails userDetails = new AuthUser(user);

                    Authentication authentication =
                        new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());

                    context.setAuthentication(authentication);
                    SecurityContextHolder.setContext(context);
                });
               
            }
        }
        
        filterChain.doFilter(request, response); 
    }
}
