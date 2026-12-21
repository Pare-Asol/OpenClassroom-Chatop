package com.openclassrooms.chatop.controller;

import com.openclassrooms.chatop.dto.*;
import com.openclassrooms.chatop.security.JwtUserIdExtractor;
import com.openclassrooms.chatop.service.RentalService;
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

    @GetMapping
    public ResponseEntity<RentalListResponse> getAll() {
        return ResponseEntity.ok(new RentalListResponse(rentalService.fetchAll()));
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<MessageResponse> create(@RequestParam("name") String name,
                                                  @RequestParam("surface") BigDecimal surface,
                                                  @RequestParam("price") BigDecimal price,
                                                  @RequestParam("description") String description,
                                                  @RequestParam(value = "picture", required = false) MultipartFile picture,
                                                  @AuthenticationPrincipal Jwt jwt) {
        CreateRentalRequest createRentalRequest = new CreateRentalRequest(name, surface, price, description);
        rentalService.create(createRentalRequest, picture, jwtUserIdExtractor.extractUserId(jwt));
        return ResponseEntity.status(HttpStatus.CREATED).body(new MessageResponse("Rental created !"));
    }

    @GetMapping("/{id}")
    public ResponseEntity<RentalResponse> getById(@PathVariable Integer id) {
        return ResponseEntity.ok(rentalService.fetch(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<MessageResponse> modify(@PathVariable Integer id,
                                                  @RequestParam("name") String name,
                                                  @RequestParam("surface") BigDecimal surface,
                                                  @RequestParam("price") BigDecimal price,
                                                  @RequestParam("description") String description) {
        UpdateRentalRequest updateRentalRequest = new UpdateRentalRequest(name, surface, price, description);
        rentalService.modify(updateRentalRequest, id);
        return ResponseEntity.ok(new MessageResponse("Rental updated !"));
    }
}