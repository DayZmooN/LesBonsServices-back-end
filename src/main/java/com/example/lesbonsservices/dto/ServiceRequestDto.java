package com.example.lesbonsservices.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

/** Prestation saisie par un professionnel. */
public record ServiceRequestDto(
        @NotBlank(message = "Le nom de la prestation est obligatoire") @Size(max = 150) String name,
        @Size(max = 2000) String description,
        @NotNull(message = "La catégorie est obligatoire") Long categoryId,
        @NotNull(message = "La durée est obligatoire") @Min(15) @Max(1440) Integer durationMinutes,
        @DecimalMin("0.00") @Digits(integer = 6, fraction = 2) BigDecimal price
) {
}
