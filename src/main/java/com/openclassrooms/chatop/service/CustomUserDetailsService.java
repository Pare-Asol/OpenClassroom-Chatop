package com.openclassrooms.chatop.service;

import java.util.List;
import java.util.NoSuchElementException;

import com.openclassrooms.chatop.security.AuthUserPrincipal;
import com.openclassrooms.chatop.model.DBUser;
import com.openclassrooms.chatop.repository.DBUserRepository;
import org.jspecify.annotations.NonNull;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final DBUserRepository dbUserRepository;

    public CustomUserDetailsService(DBUserRepository dbUserRepository) {
        this.dbUserRepository = dbUserRepository;
    }

    @Override
    public @NonNull AuthUserPrincipal loadUserByUsername(@NonNull String email) throws NoSuchElementException {
        DBUser user = dbUserRepository.findByEmail(email).orElseThrow();
        List<GrantedAuthority> authorities = List.of(new SimpleGrantedAuthority("ROLE_USER"));
        return new AuthUserPrincipal(user.getId(), user.getEmail(), user.getPassword(), authorities);
    }
}