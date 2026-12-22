package com.openclassrooms.chatop.controller;

import com.openclassrooms.chatop.dto.AuthResponse;
import com.openclassrooms.chatop.dto.LoginRequest;
import com.openclassrooms.chatop.dto.RegisterRequest;
import com.openclassrooms.chatop.dto.UserResponse;
import com.openclassrooms.chatop.model.DBUser;
import com.openclassrooms.chatop.security.JwtUserIdExtractor;
import com.openclassrooms.chatop.service.DBUserService;
import com.openclassrooms.chatop.service.JwtService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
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


    @Operation(
            summary = "Profil utilisateur courant",
            description = "Retourne les informations du compte correspondant au sujet (sub) du JWT."
    )
    @ApiResponse(
            responseCode = "200",
            description = "Utilisateur trouvé",
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = UserResponse.class)
            )
    )
    @ApiResponse(responseCode = "401", description = "JWT absent ou invalide", content = @Content)
    @GetMapping("/me")
    public ResponseEntity<UserResponse> getUserInfo(@Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt) {
        DBUser user = dbUserService.getUser(jwtUserIdExtractor.extractUserId(jwt));
        return ResponseEntity.ok(UserResponse.from(user));
    }

    @Operation(
            summary = "Connexion à un compte utilisateur",
            description = "Retourne un token JWT pour l'authentification à l'application"
    )
    @ApiResponse(
            responseCode = "200",
            description = "Utilisateur connecté",
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = AuthResponse.class)
            )
    )
    @ApiResponse(responseCode = "401", description = "Email et/ou mot de passe incorrecte", content = @Content)
    @PostMapping("/login")
    @SecurityRequirements
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest loginRequest) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginRequest.email(), loginRequest.password())
        );

        String token = jwtService.generateToken(authentication);
        return ResponseEntity.ok(new AuthResponse(token));
    }

    @Operation(
            summary = "Inscription d'un compte utilisateur",
            description = "Crée un nouveau compte utilisateur et retourne un token JWT pour l'authentification à l'application"
    )
    @ApiResponse(
            responseCode = "201",
            description = "Utilisateur créé et connecté",
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = AuthResponse.class)
            )
    )
    @ApiResponse(responseCode = "400", description = "Données d'inscription invalides", content = @Content)
    @PostMapping("/register")
    @SecurityRequirements
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest registerRequest) {
        DBUser dbUser = dbUserService.create(registerRequest);

        String token = jwtService.generateToken(dbUser);
        return ResponseEntity.ok(new AuthResponse(token));
    }
}
