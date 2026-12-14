package org.alixar.daw2.veterinaria.specifications;

import org.alixar.daw2.veterinaria.entities.Consulta;
import org.springframework.data.jpa.domain.Specification;

/**
 * Especificaciones (predicados dinámicos) de `Consulta`. Igual que en `VeterinarioSpecifications`,
 * un filtro que no aplica devuelve `cb.conjunction()` para poder encadenarlos con `.and(...)`.
 */
public class ConsultaSpecifications {

    /** Consultas de la mascota con ese id. */
    public static Specification<Consulta> hasMascota(Long mascotaId) {
        if (mascotaId == null) {
            return (root, query, cb) -> cb.conjunction();
        }
        return (root, query, cb) -> cb.equal(root.get("mascota").get("id"), mascotaId);
    }

    /** Consultas atendidas por el veterinario con ese id. */
    public static Specification<Consulta> hasVeterinario(Long veterinarioId) {
        if (veterinarioId == null) {
            return (root, query, cb) -> cb.conjunction();
        }
        return (root, query, cb) -> cb.equal(root.get("veterinario").get("id"), veterinarioId);
    }

    /** Consultas urgentes (true) o no urgentes (false). Con null no se filtra. */
    public static Specification<Consulta> isUrgente(Boolean urgente) {
        if (urgente == null) {
            return (root, query, cb) -> cb.conjunction();
        }
        return (root, query, cb) -> cb.equal(root.get("urgente"), urgente);
    }
}