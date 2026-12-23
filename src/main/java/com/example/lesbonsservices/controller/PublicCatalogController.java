package com.example.lesbonsservices.controller;

import com.example.lesbonsservices.dto.PublicDtos;
import com.example.lesbonsservices.service.PublicCatalogService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Routes accessibles sans compte. */
@RestController
@RequestMapping("/api/public")
public class PublicCatalogController {

    private final PublicCatalogService catalog;

    public PublicCatalogController(PublicCatalogService catalog) {
        this.catalog = catalog;
    }

    @GetMapping("/categories")
    public List<PublicDtos.Category> categories() {
        return catalog.categories();
    }

    @GetMapping("/professionals")
    public PublicDtos.Page<PublicDtos.ProfessionalSummary> search(
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String city,
            @RequestParam(defaultValue = "0") int page) {
        return catalog.search(categoryId, city, page);
    }

    @GetMapping("/professionals/{id}")
    public PublicDtos.ProfessionalDetail detail(@PathVariable Long id) {
        return catalog.detail(id);
    }
}
