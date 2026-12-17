package com.stackup.backend.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.stackup.backend.service.oauth.CustomOauthService;
import com.stackup.backend.utils.oauth.CookieAuthorizationRequestRepository;
import com.stackup.backend.utils.oauth.OauthSuccessHandler;

import jakarta.servlet.http.HttpServletResponse;

@EnableWebSecurity 
@Configuration 
public class SecurityConfig {

    private final JwtAuthenticator jwtAuthenticator;
    private final CustomOauthService customOauthService;
    private final OauthSuccessHandler OauthSuccessHandler;
    private final CookieAuthorizationRequestRepository cookieAuthorizationRequestRepository;

    public SecurityConfig(
        JwtAuthenticator jwtAuthenticator, 
        CustomOauthService customOauthService, 
        OauthSuccessHandler OauthSuccessHandler,
        CookieAuthorizationRequestRepository cookieAuthorizationRequestRepository
    ) {
        this.jwtAuthenticator = jwtAuthenticator;
        this.customOauthService = customOauthService;
        this.OauthSuccessHandler = OauthSuccessHandler;
        this.cookieAuthorizationRequestRepository = cookieAuthorizationRequestRepository;
    }

    @Bean 
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
            .csrf(c -> c.disable())
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
    
            .addFilterBefore(jwtAuthenticator, UsernamePasswordAuthenticationFilter.class)

            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/error", "/oauth2/authorization/*", "/login/oauth2/code/*").permitAll()

                .requestMatchers(HttpMethod.POST, "/auth/login", "/auth/register").permitAll()

                .requestMatchers(HttpMethod.POST, "/auth/code-verification").hasAuthority("EMAIL_PENDING")
                .requestMatchers(HttpMethod.POST, "/auth/new-code").hasAuthority("EMAIL_PENDING")
                .anyRequest().hasAuthority("EMAIL_VERIFIED")
            )

            .oauth2Login(oauth -> oauth
                .userInfoEndpoint(ue -> ue.userService(customOauthService))
                .authorizationEndpoint(a -> a
                    .authorizationRequestRepository(cookieAuthorizationRequestRepository)
                )
                .successHandler(OauthSuccessHandler)

                .failureHandler((request, response, exception) -> {
                    // Loga o erro EXATO do OAuth2 (ex: invalid_token, access_denied, redirect_uri_mismatch)
                    System.err.println("OAUTH2 LOGIN FAILED: " + exception.getMessage());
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
    public PasswordEncoder passwordEncoder(){
        return new BCryptPasswordEncoder(10);
    }
}
