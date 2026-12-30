package com.stackup.backend.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.stackup.backend.config.filter.AuthenticationFilter;
import com.stackup.backend.config.filter.RateLimitFilter;
import com.stackup.backend.service.oauth.CustomOauthService;
import com.stackup.backend.service.rateLimit.RateLimitService;
import com.stackup.backend.utils.oauth.OauthFailureHandler;
import com.stackup.backend.utils.oauth.OauthSuccessHandler;

import lombok.extern.slf4j.Slf4j;

@EnableWebSecurity 
@Configuration 
@Slf4j
public class SecurityConfig {

    private final AuthenticationFilter jwtAuthenticator;
    private final CustomOauthService customOauthService;
    private final OauthSuccessHandler oauthSuccessHandler;
    private final OauthFailureHandler oauthFailureHandler;

    public SecurityConfig(
        AuthenticationFilter jwtAuthenticator, 
        CustomOauthService customOauthService, 
        OauthSuccessHandler OauthSuccessHandler,
        OauthFailureHandler oauthFailureHandler
    ) {
        this.jwtAuthenticator = jwtAuthenticator;
        this.customOauthService = customOauthService;
        this.oauthSuccessHandler = OauthSuccessHandler;
        this.oauthFailureHandler = oauthFailureHandler;
    }

    @Bean
    @Order(1)
    public SecurityFilterChain oauthSecurityFilterChain(HttpSecurity http) throws Exception {
        return http
            .csrf(c -> c.disable())
            .securityMatcher("/oauth2/**", "/login/oauth2/**")
            
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED))
            .authorizeHttpRequests(auth -> auth.anyRequest().permitAll())
            
            .oauth2Login(oauth -> oauth
                .userInfoEndpoint(uie -> uie.userService(customOauthService))
                
                .successHandler(oauthSuccessHandler)
                .failureHandler(oauthFailureHandler)
            )

            .build();
    }

    @Bean 
    @Order(2)
    public SecurityFilterChain apiSecurityFilterChain(HttpSecurity http, RateLimitService rateLimitService) throws Exception {
        return http
            .csrf(c -> c.disable())
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
    
            .addFilterBefore(jwtAuthenticator, UsernamePasswordAuthenticationFilter.class)
            .addFilterAfter(new RateLimitFilter(rateLimitService), AuthenticationFilter.class)

            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/error").permitAll()
                .requestMatchers(HttpMethod.POST, "/auth/login", "/auth/register", "/auth/refresh-token").permitAll()

                .requestMatchers(HttpMethod.POST, "/auth/code-verification").hasAuthority("EMAIL_PENDING")
                .requestMatchers(HttpMethod.POST, "/auth/new-code").hasAuthority("EMAIL_PENDING")
                .anyRequest().hasAuthority("EMAIL_VERIFIED")
            )

            .build();
    }

    @Bean 
    public PasswordEncoder passwordEncoder(){
        return new BCryptPasswordEncoder(10);
    }
}