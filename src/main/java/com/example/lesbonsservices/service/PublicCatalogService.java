package com.example.lesbonsservices.service;

import com.example.lesbonsservices.dto.PublicDtos;
import com.example.lesbonsservices.model.Professional;
import com.example.lesbonsservices.repository.CategoryRepository;
import com.example.lesbonsservices.repository.ProfessionalRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

/** Consultation publique : catégories, recherche et fiches. */
@Service
@Transactional(readOnly = true)
public class PublicCatalogService {

    static final int PAGE_SIZE = 12;

    private final ProfessionalRepository professionalRepository;
    private final CategoryRepository categoryRepository;

    public PublicCatalogService(ProfessionalRepository professionalRepository, CategoryRepository categoryRepository) {
        this.professionalRepository = professionalRepository;
        this.categoryRepository = categoryRepository;
    }

    public List<PublicDtos.Category> categories() {
        return categoryRepository.findAll(Sort.by("name")).stream()
                .map(c -> new PublicDtos.Category(c.getId(), c.getName(), c.getDescription()))
                .toList();
    }

    public PublicDtos.Page<PublicDtos.ProfessionalSummary> search(Long categoryId, String city, int page) {
        Page<Professional> result = professionalRepository.search(
                categoryId,
                city == null ? "" : city.trim(),
                PageRequest.of(Math.max(page, 0), PAGE_SIZE, Sort.by("businessName", "id")));
        List<PublicDtos.ProfessionalSummary> items = result.getContent().stream().map(this::toSummary).toList();
        return new PublicDtos.Page<>(items, result.getNumber(), result.getTotalPages(), result.getTotalElements());
    }

    public PublicDtos.ProfessionalDetail detail(Long id) {
        Professional p = professionalRepository.findById(id)
                .filter(pro -> Boolean.TRUE.equals(pro.getIsActive()))
                .filter(pro -> Boolean.TRUE.equals(pro.getUser().getIsActive()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Professionnel introuvable"));
        List<PublicDtos.Service> services = activeServices(p).stream()
                .map(s -> new PublicDtos.Service(s.getId(), s.getName(), s.getDescription(),
                        s.getCategory().getName(), s.getDurationMinutes(), s.getPrice()))
                .toList();
        return new PublicDtos.ProfessionalDetail(p.getId(), p.getBusinessName(), p.getCity(), p.getDescription(), services);
    }

    private PublicDtos.ProfessionalSummary toSummary(Professional p) {
        var services = activeServices(p);
        List<String> categories = services.stream().map(s -> s.getCategory().getName()).distinct().sorted().toList();
        BigDecimal minPrice = services.stream().map(com.example.lesbonsservices.model.Service::getPrice)
                .filter(Objects::nonNull).min(Comparator.naturalOrder()).orElse(null);
        return new PublicDtos.ProfessionalSummary(p.getId(), p.getBusinessName(), p.getCity(), p.getDescription(),
                categories, minPrice);
    }

    private List<com.example.lesbonsservices.model.Service> activeServices(Professional p) {
        return p.getServices().stream().filter(s -> Boolean.TRUE.equals(s.getIsActive())).toList();
    }
}
