package com.stackup.backend.utils.oauth;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.Base64;
import java.util.Optional;

import org.jspecify.annotations.Nullable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.security.oauth2.client.web.AuthorizationRequestRepository;
import org.springframework.security.oauth2.core.endpoint.OAuth2AuthorizationRequest;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.lang.Assert;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;


@Component
public class CookieAuthorizationRequestRepository implements AuthorizationRequestRepository<OAuth2AuthorizationRequest> {
    public static final String OAUTH2_AUTHORIZATION_REQUEST_COOKIE_NAME = "oauth2_auth_request";
    private static final int COOKIE_EXPIRE_SECONDS = 180;

    @Override
    public @Nullable OAuth2AuthorizationRequest loadAuthorizationRequest(HttpServletRequest request) {

        return getCookie(request, OAUTH2_AUTHORIZATION_REQUEST_COOKIE_NAME)
            .map(this::deserialize)
            .orElse(null);
    }

    @Override
    public void saveAuthorizationRequest(
        OAuth2AuthorizationRequest authorizationRequest, 
        HttpServletRequest request,
        HttpServletResponse response
    ) {
        Assert.notNull(request, "request cannot be null");
		Assert.notNull(response, "response cannot be null");

        if (authorizationRequest == null) {
			removeAuthorizationRequest(request, response);
			return;
		}

        ResponseCookie cookie = ResponseCookie.from(OAUTH2_AUTHORIZATION_REQUEST_COOKIE_NAME, serialize(authorizationRequest))
            .path("/")
            .maxAge(COOKIE_EXPIRE_SECONDS)
            .httpOnly(true)
            .secure(true) // true em produção com HTTPS
            .sameSite("Lax")
            .build();

        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());

    }

    @Override
    public @Nullable OAuth2AuthorizationRequest removeAuthorizationRequest(
        HttpServletRequest request,
        HttpServletResponse response
    ) {
		Assert.notNull(response, "response cannot be null");

        OAuth2AuthorizationRequest oAuth2AuthorizationRequest = loadAuthorizationRequest(request);
        
        if(oAuth2AuthorizationRequest != null){
            deleteCookie(request, response, OAUTH2_AUTHORIZATION_REQUEST_COOKIE_NAME);
        }

        return oAuth2AuthorizationRequest;
    }



    private Optional<Cookie> getCookie(HttpServletRequest request, String name) {
        Assert.notNull(request, "HttpServletRequest cannot be null");
        Assert.notNull(name, "Cookie name cannot be null");

        Cookie[] cookies = request.getCookies();

        if (cookies != null && cookies.length > 0) {
            for (Cookie cookie : cookies) {
                if (cookie.getName().equals(name)) {
                    return Optional.of(cookie);
                }
            }
        }
        return Optional.empty();
    }

    private void deleteCookie(HttpServletRequest request, HttpServletResponse response, String name){
        Assert.notNull(request, "HttpServletRequest cannot be null");
        Assert.notNull(response, "HttpServletResponse name cannot be null");
        Assert.notNull(name, "Cookie name cannot be null");

        ResponseCookie cookie = ResponseCookie.from(name, "")
            .path("/")
            .maxAge(0)
            .secure(true)
            .httpOnly(true)
            .sameSite("lax")
            .build();

        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
    }

    public String serialize(OAuth2AuthorizationRequest request){
        Assert.notNull(request, "HttpServletRequest cannot be null");

       try {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ObjectOutputStream oos = new ObjectOutputStream(baos);

            oos.writeObject(request);

            byte[] bytes = baos.toByteArray();

            return Base64.getUrlEncoder().encodeToString(bytes);

        } catch (IOException io) {
            throw new IllegalArgumentException("Failed to serialize OAuth2AuthorizationRequest", io);    
        }
    }


    public OAuth2AuthorizationRequest deserialize(Cookie cookie){
        byte[] bytes = Base64.getUrlDecoder().decode(cookie.getValue());

       try {
            ByteArrayInputStream bais = new ByteArrayInputStream(bytes);
            ObjectInputStream ois = new ObjectInputStream(bais);


            return (OAuth2AuthorizationRequest) ois.readObject();

        } catch (IOException | ClassNotFoundException e) {
            throw new IllegalArgumentException("Failed to deserialize OAuth2AuthorizationRequest", e);
        }
    }

}
