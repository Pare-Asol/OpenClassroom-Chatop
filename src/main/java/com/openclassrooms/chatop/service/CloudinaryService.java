package com.openclassrooms.chatop.service;

import com.cloudinary.Cloudinary;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.Map;
import java.util.Objects;

@Service
public class CloudinaryService {

    private final Cloudinary cloudinary;

    public CloudinaryService(Cloudinary cloudinary) {
        this.cloudinary = cloudinary;
    }

    public String upload(byte[] bytes, String folder) throws IOException {
        Map<?, ?> rawImage = cloudinary.uploader().upload(
                bytes,
                Map.of("folder", folder, "resource_type", "auto")
        );
        return Objects.toString(rawImage.get("secure_url"), null);
    }
}