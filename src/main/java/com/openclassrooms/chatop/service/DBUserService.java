package com.openclassrooms.chatop.service;

import com.openclassrooms.chatop.dto.RegisterRequest;
import com.openclassrooms.chatop.dto.UserResponse;
import com.openclassrooms.chatop.model.DBUser;
import com.openclassrooms.chatop.repository.DBUserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class DBUserService {
    private final DBUserRepository dbUserRepository;
    private final PasswordEncoder passwordEncoder;

    DBUserService(DBUserRepository dbUserRepository, PasswordEncoder passwordEncoder) {
        this.dbUserRepository = dbUserRepository;
        this.passwordEncoder = passwordEncoder;
    }


    public DBUser create(RegisterRequest registerRequest) throws IllegalStateException {
        if (dbUserRepository.findByEmail(registerRequest.email()).isPresent()) {
            throw new IllegalStateException("Email already in use: " + registerRequest.email());
        }

        String hashedPassword = passwordEncoder.encode(registerRequest.password());

        DBUser dbUser = new DBUser(registerRequest.email(), registerRequest.name(), hashedPassword);

        return dbUserRepository.save(dbUser);
    }

    public UserResponse getUser(Integer userId) throws IllegalStateException {
        return dbUserRepository.findById(userId)
                .map(UserResponse::from)
                .orElseThrow(() -> new IllegalStateException("User with id " + userId + " not found in database"));
    }
}
