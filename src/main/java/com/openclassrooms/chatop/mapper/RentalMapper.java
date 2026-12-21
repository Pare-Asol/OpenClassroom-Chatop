package com.openclassrooms.chatop.mapper;

import com.openclassrooms.chatop.dto.CreateRentalRequest;
import com.openclassrooms.chatop.dto.RentalResponse;
import com.openclassrooms.chatop.dto.UpdateRentalRequest;
import com.openclassrooms.chatop.model.Rental;
import org.springframework.stereotype.Component;

@Component
public class RentalMapper {
    public Rental toEntity(CreateRentalRequest req, Integer ownerId) {
        Rental rental = new Rental();
        rental.setName(req.name());
        rental.setSurface(req.surface());
        rental.setPrice(req.price());
        rental.setDescription(req.description());
        rental.setOwnerId(ownerId);
        return rental;
    }

    public void updateEntity(Rental rental, UpdateRentalRequest req) {
        rental.setName(req.name());
        rental.setSurface(req.surface());
        rental.setPrice(req.price());
        rental.setDescription(req.description());
    }

    public RentalResponse toResponse(Rental rental) {
        return new RentalResponse(
                rental.getId(),
                rental.getName(),
                rental.getSurface(),
                rental.getPrice(),
                rental.getPicture(),
                rental.getDescription(),
                rental.getOwnerId(),
                rental.getCreatedAt(),
                rental.getUpdatedAt()
        );
    }
}