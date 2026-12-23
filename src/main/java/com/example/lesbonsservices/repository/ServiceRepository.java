package com.example.lesbonsservices.repository;

import com.example.lesbonsservices.model.Service;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ServiceRepository extends JpaRepository<Service,Long> {

    /** Ne renvoie la prestation que si elle appartient à cet utilisateur. */
    Optional<Service> findByIdAndProfessionalUserId(Long id, Long userId);
}
