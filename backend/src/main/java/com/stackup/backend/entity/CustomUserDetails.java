package com.stackup.backend.entity;

import java.util.Collection;
import java.util.Collections;
import java.util.Map;

import org.jspecify.annotations.Nullable;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.oauth2.core.user.OAuth2User;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CustomUserDetails implements UserDetails, OAuth2User {
    private final User user;

    private Collection<? extends  GrantedAuthority> authorities;

    public CustomUserDetails(User user, Collection<? extends GrantedAuthority> authorities) {
        this.user = user;
        this.authorities = authorities;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return this.authorities;
    }

    @Override
    public @Nullable String getPassword() {
        return user.getPassword();
    }

    public User getUser() {
        return user;
    }


    public @Nullable Long getId() {
        return user.getId();
    }

    @Override
    public String getUsername() {
         return this.user.getEmail();
    }

    @Override
    public Map<String, Object> getAttributes() {
        return Collections.emptyMap(); 
    }
    
    @Override
    public String getName() {
        return this.user.getEmail();
    }
}
