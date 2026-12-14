package org.alixar.daw2.veterinaria.repository;

import org.alixar.daw2.veterinaria.entities.Role;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Repositorio para la entidad Role.
 * Proporciona operaciones CRUD y la búsqueda de un rol por su nombre.
 */
public interface RoleRepository extends JpaRepository<Role, Long> {

    /**
     * Busca un rol por su nombre.
     *
     * @param name el nombre del rol (por ejemplo "ROLE_USER").
     * @return un Optional con el rol si existe, o vacío si no existe.
     */
    Optional<Role> findByName(String name);
}

