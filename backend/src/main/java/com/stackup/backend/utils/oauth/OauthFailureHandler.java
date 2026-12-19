package com.stackup.backend.utils.oauth;

import java.io.IOException;
import java.rmi.ServerException;

import org.springframework.security.core.AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationFailureHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@Component
public class OauthFailureHandler extends SimpleUrlAuthenticationFailureHandler {

    @Override
    public void onAuthenticationFailure(
        HttpServletRequest request, 
        HttpServletResponse response,
        AuthenticationException exception
    ) throws IOException, ServerException {
        HttpSession session = request.getSession(false);
        
        if(session != null){
            session.invalidate();
        }

        String error = resolveError(exception);
        String targetUrl = UriComponentsBuilder.fromPath("/auth")
            .queryParam("error", error)
            .build()
            .toUriString();

        getRedirectStrategy().sendRedirect(request, response, targetUrl);
    }

    private String resolveError(AuthenticationException exception){
        if(exception instanceof OAuth2AuthenticationException oAuth2AuthenticationException){
            String code = oAuth2AuthenticationException.getError().getErrorCode();

            return switch (code) {
                case "access_denied" -> "oauth_cancelled";
                case "authorization_request_not_found" -> "oauth_session_expired";
                case "email_not_verified" -> "email_not_verified";
                default -> "oauth_failed";
            };
        }

        return "oauth_failed";
    }
}
