package com.openclassrooms.chatop.controller;

import com.openclassrooms.chatop.dto.MessageRequest;
import com.openclassrooms.chatop.dto.MessageResponse;
import com.openclassrooms.chatop.service.MessageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping("/messages")
public class MessageController {
    private final MessageService messageService;

    public MessageController(MessageService messageService) {
        this.messageService = messageService;
    }

    @Operation(
            summary = "Envoi d'un message sur une location",
            description = "Crée un message rattaché à une location"
    )
    @ApiResponse(
            responseCode = "201",
            description = "Message envoyé",
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = MessageResponse.class)
            )
    )
    @ApiResponse(responseCode = "400", description = "Données du message invalides", content = @Content)
    @ApiResponse(responseCode = "401", description = "JWT absent ou invalide", content = @Content)
    @PostMapping
    public ResponseEntity<MessageResponse> create(@Valid @RequestBody MessageRequest messageRequest) {
        messageService.create(messageRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(new MessageResponse("Message send with success"));
    }
}
