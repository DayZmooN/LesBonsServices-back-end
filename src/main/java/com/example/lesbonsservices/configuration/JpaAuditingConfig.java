package com.example.lesbonsservices.configuration;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/** Remplit les champs @CreatedDate / @LastModifiedDate. */
@Configuration
@EnableJpaAuditing
public class JpaAuditingConfig {
}
