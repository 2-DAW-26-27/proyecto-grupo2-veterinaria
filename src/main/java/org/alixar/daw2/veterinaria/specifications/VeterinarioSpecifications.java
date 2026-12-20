package org.alixar.daw2.veterinaria.specifications;

import org.alixar.daw2.veterinaria.entities.Veterinario;
import org.springframework.data.jpa.domain.Specification;

/**
 * Especificaciones (predicados dinámicos) de `Veterinario`. Cada método devuelve un único filtro
 * si el filtro no aplica devuelve `cb.conjunction()` (siempre verdadero = «sin restricción») en vez de null,
 * así se pueden encadenar con `.and(...)` sin comprobar nada.
 */
public class VeterinarioSpecifications {

    /** Nombre que contiene el texto indicado, sin distinguir mayúsculas/minúsculas. */
    public static Specification<Veterinario> hasNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            return (root, query, cb) -> cb.conjunction();
        }
        return (root, query, cb) ->
                cb.like(cb.lower(root.get("nombre")), "%" + nombre.trim().toLowerCase() + "%");
    }

    /** Veterinario con ese id. */
    public static Specification<Veterinario> hasId(Long veterinarioId) {
        if (veterinarioId == null) {
            return (root, query, cb) -> cb.conjunction();
        }
        return (root, query, cb) -> cb.equal(root.get("id"), veterinarioId);
    }

    /** Veterinarios asignados al consultorio con ese id. */
    public static Specification<Veterinario> hasConsultorio(Long consultorioId) {
        if (consultorioId == null) {
            return (root, query, cb) -> cb.conjunction();
        }
        return (root, query, cb) -> cb.equal(root.get("consultorio").get("id"), consultorioId);
    }
}