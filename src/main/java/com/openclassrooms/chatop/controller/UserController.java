package com.openclassrooms.chatop.controller;

import com.openclassrooms.chatop.dto.UserResponse;
import com.openclassrooms.chatop.model.DBUser;
import com.openclassrooms.chatop.service.DBUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping("/user")
public class UserController {
    private final DBUserService dbUserService;

    public UserController(DBUserService dbUserService) {
        this.dbUserService = dbUserService;
    }

    @Operation(
            summary = "Profil utilisateur par id",
            description = "Retourne les informations du compte correspondant à l'identifiant."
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
    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> getUser(@Parameter(description = "Identifiant de l'utilisateur", example = "1") @PathVariable Integer id) {
        DBUser user = dbUserService.getUser(id);
        return ResponseEntity.ok(UserResponse.from(user));
    }

}
