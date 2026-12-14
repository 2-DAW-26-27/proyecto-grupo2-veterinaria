package org.alixar.daw2.veterinaria.specifications;

import org.alixar.daw2.veterinaria.entities.FichaClinica;
import org.springframework.data.jpa.domain.Specification;

/**
 * Especificaciones (predicados dinámicos) de `FichaClinica`. Un filtro que no aplica
 * devuelve `cb.conjunction()` para poder encadenarlos con `.and(...)`.
 */
public class FichaClinicaSpecifications {

    /** Ficha de la mascota con ese id. */
    public static Specification<FichaClinica> hasMascota(Long mascotaId) {
        if (mascotaId == null) {
            return (root, query, cb) -> cb.conjunction();
        }
        return (root, query, cb) -> cb.equal(root.get("mascota").get("id"), mascotaId);
    }

    /** Fichas de mascotas vacunadas (true) o no vacunadas (false). Con null no se filtra. */
    public static Specification<FichaClinica> isVacunada(Boolean vacunada) {
        if (vacunada == null) {
            return (root, query, cb) -> cb.conjunction();
        }
        return (root, query, cb) -> cb.equal(root.get("vacunada"), vacunada);
    }
}