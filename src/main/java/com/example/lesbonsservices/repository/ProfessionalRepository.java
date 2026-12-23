package com.example.lesbonsservices.repository;

import com.example.lesbonsservices.model.Professional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ProfessionalRepository extends JpaRepository<Professional,Long> {

    @Query("""
            select p from Professional p
            where p.isActive = true and p.user.isActive = true
              and (:city = '' or lower(p.city) = lower(:city))
              and (:categoryId is null or exists (
                    select s.id from Service s
                    where s.professional = p and s.category.id = :categoryId and s.isActive = true))
            """)
    Page<Professional> search(@Param("categoryId") Long categoryId, @Param("city") String city, Pageable pageable);
}
