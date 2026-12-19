package org.alixar.daw2.veterinaria.repository;

import org.alixar.daw2.veterinaria.entities.Mascota;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * Repositorio Spring Data JPA de `Mascota`. Los métodos CRUD (`findAll`, `findById`, `save`, `deleteById`...)
 * los aporta `JpaRepository`; `Mascota` no tiene campos únicos, así que no necesita consultas adicionales.
 */
public interface MascotaRepository extends JpaRepository<Mascota, Long> {

    /** Mascotas que han tenido alguna consulta con ese veterinario (para el filtro de consultas). */
    @Query("SELECT m FROM Mascota m WHERE m.id IN " +
            "(SELECT c.mascota.id FROM Consulta c WHERE c.veterinario.id = :veterinarioId) ORDER BY m.id")
    List<Mascota> findMascotasConConsultaDeVeterinario(@Param("veterinarioId") Long veterinarioId);

    /** Mascotas cuya ficha clínica tiene ese valor de vacunada (para el filtro de fichas clínicas). */
    @Query("SELECT m FROM Mascota m WHERE m.id IN " +
            "(SELECT f.mascota.id FROM FichaClinica f WHERE f.vacunada = :vacunada) ORDER BY m.id")
    List<Mascota> findMascotasConFichaVacunada(@Param("vacunada") boolean vacunada);
}