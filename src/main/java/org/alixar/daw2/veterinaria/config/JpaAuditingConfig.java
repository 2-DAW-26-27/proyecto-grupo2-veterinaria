package org.alixar.daw2.veterinaria.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * Habilita la auditoría automática de JPA, para que los campos
 * @CreatedDate y @LastModifiedDate se rellenen automáticamente
 * al crear o modificar un registro.
 */
@Configuration
@EnableJpaAuditing
public class JpaAuditingConfig {
}