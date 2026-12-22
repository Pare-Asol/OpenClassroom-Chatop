package com.openclassrooms.chatop.controller;

import com.openclassrooms.chatop.dto.*;
import com.openclassrooms.chatop.security.JwtUserIdExtractor;
import com.openclassrooms.chatop.service.RentalService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;

@RestController
@RequestMapping("/rentals")
public class RentalController {

    private final RentalService rentalService;
    private final JwtUserIdExtractor jwtUserIdExtractor;

    public RentalController(RentalService rentalService, JwtUserIdExtractor jwtUserIdExtractor) {
        this.rentalService = rentalService;
        this.jwtUserIdExtractor = jwtUserIdExtractor;
    }

    @Operation(
            summary = "Liste des locations",
            description = "Retourne toutes les locations."
    )
    @ApiResponse(
            responseCode = "200",
            description = "Liste envoyée",
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = RentalListResponse.class)
            )
    )
    @ApiResponse(responseCode = "401", description = "JWT absent ou invalide", content = @Content)
    @GetMapping
    public ResponseEntity<RentalListResponse> getAll() {
        return ResponseEntity.ok(new RentalListResponse(rentalService.fetchAll()));
    }

    @Operation(
            summary = "Création d'une location",
            description = "Crée une location et enregistre son image."
    )
    @ApiResponse(
            responseCode = "201",
            description = "Location créée",
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = MessageResponse.class)
            )
    )
    @ApiResponse(responseCode = "401", description = "JWT absent ou invalide", content = @Content)
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<MessageResponse> create(@RequestParam("name") String name,
                                                  @RequestParam("surface") BigDecimal surface,
                                                  @RequestParam("price") BigDecimal price,
                                                  @RequestParam("description") String description,
                                                  @RequestParam(value = "picture", required = false) MultipartFile picture,
                                                  @Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt) {
        CreateRentalRequest createRentalRequest = new CreateRentalRequest(name, surface, price, description);
        rentalService.create(createRentalRequest, picture, jwtUserIdExtractor.extractUserId(jwt));
        return ResponseEntity.status(HttpStatus.CREATED).body(new MessageResponse("Rental created !"));
    }

    @Operation(
            summary = "Location par id",
            description = "Retourne la location correspondant à l'identifiant"
    )
    @ApiResponse(
            responseCode = "200",
            description = "Location trouvée",
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = RentalResponse.class)
            )
    )
    @ApiResponse(responseCode = "401", description = "JWT absent ou invalide", content = @Content)
    @GetMapping("/{id}")
    public ResponseEntity<RentalResponse> getById(@Parameter(description = "Identifiant de la location", example = "1") @PathVariable Integer id) {
        return ResponseEntity.ok(rentalService.fetch(id));
    }

    @Operation(
            summary = "Modification d'une location par id",
            description = "Modifie la location correspondant à l'identifiant"
    )
    @ApiResponse(
            responseCode = "200",
            description = "Location modifiée",
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = MessageResponse.class)
            )
    )
    @ApiResponse(responseCode = "401", description = "JWT absent ou invalide", content = @Content)
    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<MessageResponse> modify(@Parameter(description = "Identifiant de la location", example = "1") @PathVariable Integer id,
                                                  @RequestParam("name") String name,
                                                  @RequestParam("surface") BigDecimal surface,
                                                  @RequestParam("price") BigDecimal price,
                                                  @RequestParam("description") String description) {
        UpdateRentalRequest updateRentalRequest = new UpdateRentalRequest(name, surface, price, description);
        rentalService.modify(updateRentalRequest, id);
        return ResponseEntity.ok(new MessageResponse("Rental updated !"));
    }
}