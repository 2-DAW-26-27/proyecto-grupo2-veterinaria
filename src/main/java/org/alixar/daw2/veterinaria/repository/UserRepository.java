package org.alixar.daw2.veterinaria.repository;

import org.alixar.daw2.veterinaria.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Repositorio para la entidad User.
 * Proporciona operaciones CRUD y la búsqueda de un usuario por su email.
 */
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * Busca un usuario por su email.
     *
     * @param email el email a buscar.
     * @return un Optional con el usuario si existe, o vacío si no existe.
     */
    Optional<User> findByEmail(String email);
    Optional<User> findByEmailIgnoreCase(String email);
    Optional<User> findByUsername(String username);
    boolean existsByUsername(String username);
    boolean existsByEmailIgnoreCase(String email);
}
