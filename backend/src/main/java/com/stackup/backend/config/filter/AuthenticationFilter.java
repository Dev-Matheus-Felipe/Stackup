package com.stackup.backend.config.filter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.stackup.backend.entity.CustomUserDetails;
import com.stackup.backend.enums.TokenType;
import com.stackup.backend.repository.UserRepository;
import com.stackup.backend.service.token.TokenService;

import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class AuthenticationFilter extends OncePerRequestFilter {

    private final TokenService tokenService;
    private final UserRepository userRepository;

    @Value("${JWT_ACCESS_TOKEN}")
    private String accessKey;

    public AuthenticationFilter(TokenService tokenService, UserRepository userRepository){
        this.tokenService = tokenService;
        this.userRepository = userRepository;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
    
		String header = request.getHeader("Authorization");         
        
        try {
            if(header != null && header.startsWith("Bearer ")){
                Claims claims = tokenService.validateToken(header.substring(7), accessKey);

                String tokenKeyType = claims.get("tokenType", String.class);

                if ( claims != null && 
                    (
                        TokenType.ACCESS.name().equals(tokenKeyType) ||
                        TokenType.PENDING.name().equals(tokenKeyType)
                    )
                ) {
                    
                    if(claims != null){
                        Long userId = Long.parseLong(claims.getSubject());
                        
                        userRepository.findById(userId).ifPresent(user -> {
                            SecurityContext context = SecurityContextHolder.createEmptyContext();
                            List<GrantedAuthority> authorities = new ArrayList<>();
                            
                            authorities.add(new SimpleGrantedAuthority(user.getEmailVerified() 
                                ? "EMAIL_VERIFIED" 
                                : "EMAIL_PENDING"
                        ));
                        
                        CustomUserDetails userDetails = new CustomUserDetails(user, authorities);
                        
                        Authentication authentication =
                        new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
                        
                            context.setAuthentication(authentication);
                            SecurityContextHolder.setContext(context);
                        });
                        
                    }   
                } 
            }
        } catch (Exception ex) {
            SecurityContextHolder.clearContext();
            log.error("Error setting authentication in security context", ex);}
            
            
        filterChain.doFilter(request, response); 
    }
}
