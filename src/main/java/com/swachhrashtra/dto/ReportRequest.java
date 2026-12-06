package com.swachhrashtra.dto;

import com.swachhrashtra.model.UrgencyLevel;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

@Data
public class ReportRequest {

    @NotBlank(message = "Locality is required")
    private String locality;

    @NotBlank(message = "Please describe the exact spot")
    private String locationText;

    private String description;

    @NotNull(message = "Select an urgency level")
    private UrgencyLevel urgency;

    private String imageUrl;

    private MultipartFile imageFile;
}