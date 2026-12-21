package com.openclassrooms.chatop.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(name = "messages")
@Getter
@Setter
@NoArgsConstructor
public class Message {
    public Message(Integer rentalId, Integer userId, String messageText) {
        this.rentalId = rentalId;
        this.userId = userId;
        this.messageText = messageText;
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @Column(name = "rental_id")
    private Integer rentalId;
    @Column(name = "user_id")
    private Integer userId;
    @Column(name = "message")
    private String messageText;
    @Column(name = "created_at", insertable = false, updatable = false)
    private Instant createdAt;
    @Column(name = "updated_at", insertable = false, updatable = false)
    private Instant updatedAt;
}
