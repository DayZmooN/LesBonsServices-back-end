package com.example.lesbonsservices.controller;

import com.example.lesbonsservices.dto.ServiceListDto;
import com.example.lesbonsservices.dto.ServiceRequestDto;
import com.example.lesbonsservices.service.ManageServiceProfessional;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/professionals/services")
@PreAuthorize("hasRole('PROFESSIONAL')")
public class ManageServiceController {

    private final ManageServiceProfessional manageService;

    public ManageServiceController(ManageServiceProfessional manageService) {
        this.manageService = manageService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ServiceListDto create(Authentication auth, @Valid @RequestBody ServiceRequestDto dto) {
        return manageService.create(Long.parseLong(auth.getName()), dto);
    }

    @PutMapping("/{id}")
    public ServiceListDto update(Authentication auth, @PathVariable Long id, @Valid @RequestBody ServiceRequestDto dto) {
        return manageService.update(Long.parseLong(auth.getName()), id, dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(Authentication auth, @PathVariable Long id) {
        manageService.delete(Long.parseLong(auth.getName()), id);
    }
}
