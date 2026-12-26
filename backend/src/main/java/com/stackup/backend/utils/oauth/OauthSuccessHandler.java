package com.stackup.backend.utils.oauth;


import java.io.IOException;

import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import com.stackup.backend.entity.CustomUserDetails;
import com.stackup.backend.service.token.TokenService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@Component
public class OauthSuccessHandler extends SimpleUrlAuthenticationSuccessHandler {
    private final TokenService tokenService;

    public OauthSuccessHandler(TokenService tokenService) {
        this.tokenService = tokenService;
    }   

    @Override
    public void onAuthenticationSuccess(
        HttpServletRequest request,
        HttpServletResponse response,
        Authentication authentication
    ) throws IOException {        
        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();

        String token = tokenService.createAcessToken(userDetails.getUser());

        ResponseCookie cookie = ResponseCookie.from("stackup_token", token)
                .httpOnly(true)
                .secure(false) // true em produção com HTTPS
                .path("/")
                .maxAge(3600 * 8)
                .sameSite("Lax")
                .build();

        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());

        HttpSession session = request.getSession(false);
        
        if(session != null){
            session.invalidate();
        }

        // 4. Redireciona o navegador de volta para o Next.js
        getRedirectStrategy().sendRedirect(request, response, "/");
    }

}
