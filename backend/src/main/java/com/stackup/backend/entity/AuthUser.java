package com.stackup.backend.entity;

import java.util.Collection;
import java.util.List;

import org.jspecify.annotations.Nullable;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

public class AuthUser implements UserDetails{
    private final User user;

    public AuthUser(User user){
        this.user = user;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority(user.getEmailVerified() ? "EMAIL_VERIFIED" : "EMAIL_PENDING"));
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
         return user.getUsername();
    }
}
