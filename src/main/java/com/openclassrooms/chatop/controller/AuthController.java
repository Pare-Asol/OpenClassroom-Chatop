package com.openclassrooms.chatop.controller;

import com.openclassrooms.chatop.dto.AuthResponse;
import com.openclassrooms.chatop.dto.LoginRequest;
import com.openclassrooms.chatop.dto.RegisterRequest;
import com.openclassrooms.chatop.dto.UserResponse;
import com.openclassrooms.chatop.model.DBUser;
import com.openclassrooms.chatop.security.JwtUserIdExtractor;
import com.openclassrooms.chatop.service.DBUserService;
import com.openclassrooms.chatop.service.JwtService;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final DBUserService dbUserService;
    private final JwtUserIdExtractor jwtUserIdExtractor;

    public AuthController(AuthenticationManager authenticationManager, JwtService jwtService, DBUserService dbUserService, JwtUserIdExtractor jwtUserIdExtractor) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.dbUserService = dbUserService;
        this.jwtUserIdExtractor = jwtUserIdExtractor;
    }

    @GetMapping("/me")
    public ResponseEntity<UserResponse> getUserInfo(@AuthenticationPrincipal Jwt jwt) {
        DBUser user = dbUserService.getUser(jwtUserIdExtractor.extractUserId(jwt));
        return ResponseEntity.ok(UserResponse.from(user));
    }

    @PostMapping("/login") @SecurityRequirements
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest loginRequest) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginRequest.email(), loginRequest.password())
        );

        String token = jwtService.generateToken(authentication);
        return ResponseEntity.ok(new AuthResponse(token));
    }

    @PostMapping("/register") @SecurityRequirements
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest registerRequest) {
        DBUser dbUser = dbUserService.create(registerRequest);

        String token = jwtService.generateToken(dbUser);
        return ResponseEntity.ok(new AuthResponse(token));
    }
}
