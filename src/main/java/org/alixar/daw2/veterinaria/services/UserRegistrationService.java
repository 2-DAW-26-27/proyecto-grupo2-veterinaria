package org.alixar.daw2.veterinaria.services;

import org.alixar.daw2.veterinaria.dto.OAuth2RegisterForm;
import org.alixar.daw2.veterinaria.dto.RegisterForm;
import org.alixar.daw2.veterinaria.entities.Role;
import org.alixar.daw2.veterinaria.entities.User;
import org.alixar.daw2.veterinaria.entities.UserIdentity;
import org.alixar.daw2.veterinaria.oauth2.PendingOAuth2Registration;
import org.alixar.daw2.veterinaria.repository.RoleRepository;
import org.alixar.daw2.veterinaria.repository.UserIdentityRepository;
import org.alixar.daw2.veterinaria.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

/** Crea usuarios nuevos (con contraseña o con proveedor). Todos reciben ROLE_USER. */
@Service
public class UserRegistrationService {

    private static final String DEFAULT_ROLE = "ROLE_USER";

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserIdentityRepository identityRepository;
    private final PasswordEncoder passwordEncoder;

    public UserRegistrationService(UserRepository userRepository, RoleRepository roleRepository,
                                   UserIdentityRepository identityRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.identityRepository = identityRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public boolean usernameExists(String username) {
        return userRepository.existsByUsername(username);
    }

    public boolean emailExists(String email) {
        return email != null && !email.isBlank() && userRepository.existsByEmailIgnoreCase(email);
    }

    /** Registro clásico: usuario, email y contraseña cifrada con BCrypt. */
    @Transactional
    public User registerWithPassword(RegisterForm form) {
        User user = newUser(form.getUsername(), form.getEmail(), form.getFirstName(), form.getLastName());
        user.setPassword(passwordEncoder.encode(form.getPassword()));
        return userRepository.save(user);
    }

    /** Registro con proveedor: sin contraseña y con la cuenta externa ya vinculada. */
    @Transactional
    public User registerWithProvider(PendingOAuth2Registration pending, OAuth2RegisterForm form) {
        // Si el proveedor garantiza el email, no se puede modificar
        String email = pending.emailVerified() ? pending.email() : form.getEmail();
        User user = newUser(form.getUsername(), email, form.getFirstName(), form.getLastName());
        user = userRepository.save(user);

        UserIdentity identity = new UserIdentity();
        identity.setUser(user);
        identity.setProvider(pending.provider());
        identity.setProviderUserId(pending.providerUserId());
        identity.setProviderUsername(pending.username());
        identity.setEmail(pending.email());
        identity.setAvatarUrl(pending.avatarUrl());
        identity.setLinkedAt(LocalDateTime.now());
        identity.setLastLoginAt(LocalDateTime.now());
        identityRepository.save(identity);
        return user;
    }

    /** Propone un nombre de usuario válido y libre a partir del que da el proveedor (albrtgc, albrtgc1...). */
    public String proposeUsername(String providerUsername) {
        String base = providerUsername == null ? "" : providerUsername;
        int at = base.indexOf('@');
        if (at > 0) base = base.substring(0, at);
        base = base.replaceAll("[^a-zA-Z0-9._-]", "");
        if (base.length() < 3) base = base + "user";
        if (base.length() > 40) base = base.substring(0, 40);
        String candidate = base;
        int n = 1;
        while (userRepository.existsByUsername(candidate)) {
            candidate = base + n++;
        }
        return candidate;
    }

    private User newUser(String username, String email, String firstName, String lastName) {
        User user = new User();
        user.setUsername(username);
        user.setEmail(email == null || email.isBlank() ? null : email.trim());
        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setEnabled(true);
        Role role = roleRepository.findByName(DEFAULT_ROLE)
                .orElseGet(() -> roleRepository.save(new Role(DEFAULT_ROLE)));
        Set<Role> roles = new HashSet<>();
        roles.add(role);
        user.setRoles(roles);
        return user;
    }
}

