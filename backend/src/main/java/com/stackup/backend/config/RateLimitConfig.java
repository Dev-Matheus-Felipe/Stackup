package com.stackup.backend.config;

import java.io.IOException;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import com.stackup.backend.entity.CustomUserDetails;
import com.stackup.backend.service.rateLimit.RateLimitService;

import io.github.bucket4j.Bucket;
import io.github.bucket4j.ConsumptionProbe;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class RateLimitConfig extends OncePerRequestFilter {

    private final RateLimitService rateLimitService;

    public RateLimitConfig(RateLimitService rateLimitService){
        this.rateLimitService = rateLimitService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Bucket bucket;

        if(
            authentication != null  && 
            authentication.isAuthenticated() && 
            authentication.getPrincipal() instanceof CustomUserDetails userDetails
        ){
            bucket = rateLimitService.resolveUserBucket(String.valueOf(userDetails.getId()));
        
        } else bucket = rateLimitService.resolveIpBucket(getClientIp(request));

        ConsumptionProbe probe = bucket.tryConsumeAndReturnRemaining(1);

        if(probe.isConsumed()){
            filterChain.doFilter(request, response);
        
        } else {
            response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
            response.setContentType("application/json");
            response.getWriter().write("{\"message\": \"Too many requests!\"}");
        }

    }

    private String getClientIp(HttpServletRequest request){
        String forwarded = request.getHeader("X-Forwarded-For");

        if(forwarded != null && !forwarded.isBlank()){
            return forwarded.split(",")[0];
        }

        return request.getRemoteAddr();
    }

}
