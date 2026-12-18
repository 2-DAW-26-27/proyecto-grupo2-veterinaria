package org.alixar.daw2.veterinaria.oauth2;

import java.io.Serializable;

/** Datos del proveedor guardados en sesión mientras el usuario completa su registro. */
public record PendingOAuth2Registration(String provider, String providerUserId, String username,
                                        String email, boolean emailVerified, String name,
                                        String avatarUrl) implements Serializable {

    public static PendingOAuth2Registration from(OAuth2UserInfo info) {
        return new PendingOAuth2Registration(info.getProvider(), info.getId(), info.getUsername(),
                info.getEmail(), info.isEmailVerified(), info.getName(), info.getAvatarUrl());
    }
}

