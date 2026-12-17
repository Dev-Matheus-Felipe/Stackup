package com.stackup.backend.service.oauth;

import java.util.List;
import java.util.UUID;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

import com.stackup.backend.entity.CustomUserDetails;
import com.stackup.backend.entity.User;
import com.stackup.backend.enums.ProviderType;
import com.stackup.backend.repository.UserRepository;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class CustomOauthService extends DefaultOAuth2UserService {

    private final UserRepository userRepository;

    public CustomOauthService(UserRepository userRepository){
        this.userRepository = userRepository;
    }

    @Override
    public OAuth2User loadUser(OAuth2UserRequest oAuth2UserRequest) throws OAuth2AuthenticationException {
        OAuth2User oAuth2User = super.loadUser(oAuth2UserRequest);
        
        String name = oAuth2User.getAttribute("name");
        String email = oAuth2User.getAttribute("email");
        String avatar = oAuth2User.getAttribute("picture");

        List<GrantedAuthority> authorities = List.of(
                new SimpleGrantedAuthority("EMAIL_VERIFIED")
        );

        log.info("=== GOOGLE ID TOKEN CLAIMS ===");
    oAuth2User.getAttributes().forEach((key, value) -> log.info("{} = {}", key, value));


        if(email == null || email.isBlank()){
           throw new OAuth2AuthenticationException("Email not provided by the OAuth2 provider");
        }

        User existingUser = userRepository.findByEmail(email).orElse(null);

        if(existingUser != null){
            if(existingUser.getProvider() != ProviderType.GOOGLE){
                throw new OAuth2AuthenticationException("Email not provided by the OAuth2 provider");
            }

            if(avatar != null && !avatar.isBlank()){
                existingUser.setAvatar(avatar);
            }
            
            existingUser.setEmailVerified(true);
            existingUser.setName(name);
            
            log.warn(name);
            userRepository.save(existingUser);

            return new CustomUserDetails(existingUser, authorities);
        }

        String base = name.split("\\s+")[0];
        String username = base.substring(0, Math.min(9, base.length())) + "-" + UUID.randomUUID().toString().substring(0, 10);

        User newUser = new User(name, username, email, null, avatar, true, ProviderType.GOOGLE); 
        userRepository.save(newUser);

        

        return new CustomUserDetails(newUser, authorities);
    }
}
