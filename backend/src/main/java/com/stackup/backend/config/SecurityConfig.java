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

import com.stackup.backend.service.oauth.CustomOauthService;
import com.stackup.backend.service.rateLimit.RateLimitService;
import com.stackup.backend.utils.oauth.OauthSuccessHandler;

import jakarta.servlet.http.HttpServletResponse;

@EnableWebSecurity 
@Configuration 
public class SecurityConfig {

    private final JwtAuthenticator jwtAuthenticator;
    private final CustomOauthService customOauthService;
    private final OauthSuccessHandler OauthSuccessHandler;

    public SecurityConfig(
        JwtAuthenticator jwtAuthenticator, 
        CustomOauthService customOauthService, 
        OauthSuccessHandler OauthSuccessHandler
    ) {
        this.jwtAuthenticator = jwtAuthenticator;
        this.customOauthService = customOauthService;
        this.OauthSuccessHandler = OauthSuccessHandler;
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
                .userInfoEndpoint(ue -> ue.userService(customOauthService))

                .successHandler(OauthSuccessHandler)

                .failureHandler((request, response, exception) -> {
                    exception.printStackTrace();

                    response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                    response.setContentType("application/json");
                    response.getWriter().write("""
                        {"ok": false, "error": "%s"}
                    """.formatted(exception.getMessage()));
                })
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
            .addFilterAfter(new RateLimitConfig(rateLimitService), JwtAuthenticator.class)

            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/error").permitAll()
                .requestMatchers(HttpMethod.POST, "/auth/login", "/auth/register").permitAll()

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
