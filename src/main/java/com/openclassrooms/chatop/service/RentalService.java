package com.openclassrooms.chatop.service;

import com.openclassrooms.chatop.dto.CreateRentalRequest;
import com.openclassrooms.chatop.dto.RentalResponse;
import com.openclassrooms.chatop.dto.UpdateRentalRequest;
import com.openclassrooms.chatop.mapper.RentalMapper;
import com.openclassrooms.chatop.model.Rental;
import com.openclassrooms.chatop.repository.RentalRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@Service
public class RentalService {
    private final RentalRepository rentalRepository;
    private final RentalMapper rentalMapper;
    private final CloudinaryService cloudinaryService;

    RentalService(RentalRepository rentalRepository, RentalMapper rentalMapper, CloudinaryService cloudinaryService) {
        this.rentalRepository = rentalRepository;
        this.rentalMapper = rentalMapper;
        this.cloudinaryService = cloudinaryService;
    }

    public Iterable<RentalResponse> fetchAll() {
        return rentalRepository.findAll().stream().map(rentalMapper::toResponse).toList();
    }

    public RentalResponse fetch(Integer id) {
        return rentalMapper.toResponse(rentalRepository.findById(id).orElseThrow());
    }

    public void create(CreateRentalRequest createRentalRequest, MultipartFile picture, Integer ownerId) {
        Rental newRental = rentalMapper.toEntity(createRentalRequest, ownerId);
        try {
            String publicUrl = cloudinaryService.upload(picture.getBytes(), "chatop");
            newRental.setPicture(publicUrl);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to upload rental picture", e);
        }
        rentalRepository.save(newRental);
    }

    public void modify(UpdateRentalRequest updateRentalRequest, Integer id) {
        Rental rental = rentalRepository.findById(id).orElseThrow();
        rentalMapper.updateEntity(rental, updateRentalRequest);
        rentalRepository.save(rental);
    }
}
