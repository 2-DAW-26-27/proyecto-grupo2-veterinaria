package org.alixar.daw2.veterinaria.services;

import org.alixar.daw2.veterinaria.entities.Role;
import org.alixar.daw2.veterinaria.entities.User;
import org.alixar.daw2.veterinaria.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * Servicio que le dice a Spring Security cómo cargar un usuario desde la base de datos.
 * Spring Security lo llama con el valor escrito en el campo de login (el email).
 */
@Service
public class CustomUserDetailsService implements UserDetailsService {

    @Autowired
    private UserRepository userRepository;

    /**
     * Carga los detalles del usuario a partir de su email.
     *
     * @param email El email escrito en el formulario de login.
     * @return Un objeto UserDetails con la información de autenticación del usuario.
     * @throws UsernameNotFoundException Si no existe ningún usuario con ese email.
     */
    @Override
    public UserDetails loadUserByUsername(String identifier) throws UsernameNotFoundException {
        // El formulario de login manda el email; el login con Facebook manda el username
        User user = userRepository.findByEmail(identifier)
                .or(() -> userRepository.findByUsername(identifier))
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado: " + identifier));

        // Los usuarios que solo entran con un proveedor no tienen contraseña: se usa "" (nunca coincide)
        String password = user.getPassword() != null ? user.getPassword() : "";

        return org.springframework.security.core.userdetails.User.withUsername(user.getEmail())
                .password(password) // <-- antes era user.getPassword(), que puede ser null
                .authorities(user.getRoles().stream()
                        .map(Role::getName)
                        .toArray(String[]::new))
                .accountExpired(false)
                .accountLocked(false)
                .credentialsExpired(false)
                .disabled(!user.isEnabled())
                .build();
    }
}

