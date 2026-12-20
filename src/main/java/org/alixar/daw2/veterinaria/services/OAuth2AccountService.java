package org.alixar.daw2.veterinaria.services;

import org.alixar.daw2.veterinaria.entities.User;
import org.alixar.daw2.veterinaria.entities.UserIdentity;
import org.alixar.daw2.veterinaria.oauth2.OAuth2UserInfo;
import org.alixar.daw2.veterinaria.repository.UserIdentityRepository;
import org.alixar.daw2.veterinaria.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/** Busca, vincula y desvincula identidades externas. Las excepciones llevan una clave de mensaje i18n. */
@Service
public class OAuth2AccountService {

    private static final Logger logger = LoggerFactory.getLogger(OAuth2AccountService.class);

    private final UserRepository userRepository;
    private final UserIdentityRepository identityRepository;

    public OAuth2AccountService(UserRepository userRepository, UserIdentityRepository identityRepository) {
        this.userRepository = userRepository;
        this.identityRepository = identityRepository;
    }

    /**
     * Busca el usuario local de una cuenta externa:
     * 1) identidad ya vinculada; 2) mismo email, solo si el proveedor lo garantiza verificado (se vincula);
     * 3) nada -> Optional.empty() y el handler lleva al registro.
     */
    @Transactional
    public Optional<User> resolveUser(OAuth2UserInfo info) {
        Optional<UserIdentity> existing =
                identityRepository.findByProviderAndProviderUserId(info.getProvider(), info.getId());
        if (existing.isPresent()) {
            UserIdentity identity = existing.get();
            refresh(identity, info);
            identity.setLastLoginAt(LocalDateTime.now());
            return userRepository.findById(identity.getUser().getId());
        }
        if (info.isEmailVerified() && info.getEmail() != null) {
            Optional<User> byEmail = userRepository.findByEmailIgnoreCase(info.getEmail());
            if (byEmail.isPresent()
                    && identityRepository.findByUserIdAndProvider(byEmail.get().getId(), info.getProvider()).isEmpty()) {
                User user = byEmail.get();
                logger.info("Vinculando automáticamente {} ({}) al usuario {} por email verificado",
                        info.getProvider(), info.getId(), user.getUsername());
                createIdentity(user, info);
                return Optional.of(user);
            }
        }
        return Optional.empty();
    }

    /** Vincula una cuenta externa a un usuario con sesión. */
    @Transactional
    public void link(Long userId, OAuth2UserInfo info) {
        Optional<UserIdentity> existing =
                identityRepository.findByProviderAndProviderUserId(info.getProvider(), info.getId());
        if (existing.isPresent()) {
            boolean mine = existing.get().getUser().getId().equals(userId);
            throw new IllegalStateException(mine ? "msg.oauth.link.already" : "msg.oauth.link.otherUser");
        }
        if (identityRepository.findByUserIdAndProvider(userId, info.getProvider()).isPresent()) {
            throw new IllegalStateException("msg.oauth.link.providerTaken");
        }
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalStateException("msg.oauth.error.generic"));
        createIdentity(user, info);
    }

    /** Desvincula una cuenta; no se puede quitar el último método de acceso de un usuario sin contraseña. */
    @Transactional
    public void unlink(Long userId, Long identityId) {
        UserIdentity identity = identityRepository.findById(identityId)
                .filter(i -> i.getUser().getId().equals(userId))
                .orElseThrow(() -> new IllegalStateException("msg.oauth.error.generic"));
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalStateException("msg.oauth.error.generic"));
        boolean hasPassword = user.getPassword() != null && !user.getPassword().isBlank();
        if (!hasPassword && identityRepository.countByUserId(userId) <= 1) {
            throw new IllegalStateException("msg.oauth.unlink.last");
        }
        identityRepository.delete(identity);
    }

    @Transactional(readOnly = true)
    public List<UserIdentity> findIdentities(Long userId) {
        return identityRepository.findByUserIdOrderByProviderAsc(userId);
    }

    @Transactional(readOnly = true)
    public Optional<User> findUser(Long userId) {
        return userRepository.findById(userId);
    }

    @Transactional(readOnly = true)
    public Optional<User> findByIdentifier(String identifier) {
        return userRepository.findByEmail(identifier)
                .or(() -> userRepository.findByUsername(identifier));
    }

    private void createIdentity(User user, OAuth2UserInfo info) {
        UserIdentity identity = new UserIdentity();
        identity.setUser(user);
        identity.setProvider(info.getProvider());
        identity.setProviderUserId(info.getId());
        identity.setLinkedAt(LocalDateTime.now());
        identity.setLastLoginAt(LocalDateTime.now());
        refresh(identity, info);
        identityRepository.save(identity);
    }

    private void refresh(UserIdentity identity, OAuth2UserInfo info) {
        identity.setProviderUsername(info.getUsername());
        identity.setEmail(info.getEmail());
        identity.setAvatarUrl(info.getAvatarUrl());
    }
}