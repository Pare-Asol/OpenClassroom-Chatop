package com.openclassrooms.chatop.service;

import com.openclassrooms.chatop.dto.MessageRequest;
import com.openclassrooms.chatop.model.Message;
import com.openclassrooms.chatop.repository.MessageRepository;
import org.springframework.stereotype.Service;

@Service
public class MessageService {
    private final MessageRepository messageRepository;

    MessageService(MessageRepository messageRepository) {
        this.messageRepository = messageRepository;
    }

    public void create(MessageRequest messageRequest) throws IllegalStateException {
        Message message = new Message(messageRequest.rentalId(), messageRequest.userId(), messageRequest.message());
        messageRepository.save(message);
    }
}
