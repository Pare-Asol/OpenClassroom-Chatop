package com.openclassrooms.chatop.security;

import org.jspecify.annotations.NullMarked;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;

public record AuthUserPrincipal(
        Integer id,
        String email,
        String password,
        Collection<? extends GrantedAuthority> authorities
) implements UserDetails {
    @Override public @NullMarked String getUsername() { return email; }
    @Override public String getPassword() { return password; }
    @Override public @NullMarked Collection<? extends GrantedAuthority> getAuthorities() { return authorities; }
}