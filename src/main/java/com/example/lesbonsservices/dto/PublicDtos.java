package com.example.lesbonsservices.dto;

import java.math.BigDecimal;
import java.util.List;

/** Données visibles sans compte : ni e-mail, ni téléphone, ni adresse. */
public final class PublicDtos {

    private PublicDtos() {
    }

    public record Category(Long id, String name, String description) {
    }

    public record ProfessionalSummary(Long id, String businessName, String city, String description,
                                      List<String> categories, BigDecimal minPrice) {
    }

    public record Service(Long id, String name, String description, String categoryName,
                          Integer durationMinutes, BigDecimal price) {
    }

    public record ProfessionalDetail(Long id, String businessName, String city, String description,
                                     List<Service> services) {
    }

    public record Page<T>(List<T> items, int page, int totalPages, long totalItems) {
    }
}
