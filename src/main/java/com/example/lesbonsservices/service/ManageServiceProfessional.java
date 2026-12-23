package com.example.lesbonsservices.service;

import com.example.lesbonsservices.dto.ServiceListDto;
import com.example.lesbonsservices.dto.ServiceRequestDto;
import com.example.lesbonsservices.exception.BadRequestUsedException;
import com.example.lesbonsservices.model.Professional;
import com.example.lesbonsservices.model.User;
import com.example.lesbonsservices.repository.CategoryRepository;
import com.example.lesbonsservices.repository.ServiceRepository;
import com.example.lesbonsservices.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/** Ajout, modification et retrait des prestations du professionnel connecté. */
@Service
@Transactional
public class ManageServiceProfessional {

    private final UserRepository userRepository;
    private final ServiceRepository serviceRepository;
    private final CategoryRepository categoryRepository;

    public ManageServiceProfessional(UserRepository userRepository, ServiceRepository serviceRepository,
                                     CategoryRepository categoryRepository) {
        this.userRepository = userRepository;
        this.serviceRepository = serviceRepository;
        this.categoryRepository = categoryRepository;
    }

    public ServiceListDto create(Long userId, ServiceRequestDto dto) {
        Professional professional = userRepository.findById(userId)
                .map(User::getProfessional)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN, "Access denied"));
        var service = new com.example.lesbonsservices.model.Service();
        service.setProfessional(professional);
        apply(service, dto);
        return toDto(serviceRepository.save(service));
    }

    public ServiceListDto update(Long userId, Long serviceId, ServiceRequestDto dto) {
        var service = owned(userId, serviceId);
        apply(service, dto);
        return toDto(service);
    }

    /** Retrait logique : les rendez-vous existants gardent leur prestation. */
    public void delete(Long userId, Long serviceId) {
        owned(userId, serviceId).setIsActive(false);
    }

    private com.example.lesbonsservices.model.Service owned(Long userId, Long serviceId) {
        return serviceRepository.findByIdAndProfessionalUserId(serviceId, userId)
                .filter(s -> Boolean.TRUE.equals(s.getIsActive()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Prestation introuvable"));
    }

    private void apply(com.example.lesbonsservices.model.Service service, ServiceRequestDto dto) {
        service.setCategory(categoryRepository.findById(dto.categoryId())
                .orElseThrow(() -> new BadRequestUsedException("Catégorie inconnue")));
        service.setName(dto.name().trim());
        service.setDescription(dto.description());
        service.setDurationMinutes(dto.durationMinutes());
        service.setPrice(dto.price());
    }

    private ServiceListDto toDto(com.example.lesbonsservices.model.Service s) {
        ServiceListDto dto = new ServiceListDto();
        dto.setId(s.getId());
        dto.setName(s.getName());
        dto.setDescription(s.getDescription());
        dto.setCategoryId(s.getCategory().getId());
        dto.setCategoryName(s.getCategory().getName());
        dto.setDurationMinutes(s.getDurationMinutes());
        dto.setPrice(s.getPrice());
        return dto;
    }
}
