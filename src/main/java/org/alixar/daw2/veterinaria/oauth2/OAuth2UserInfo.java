package org.alixar.daw2.veterinaria.oauth2;

import java.util.Map;

public abstract class OAuth2UserInfo {

    protected final Map<String, Object> attributes;

    protected OAuth2UserInfo(Map<String, Object> attributes) {
        this.attributes = attributes;
    }

    /** Identificador del proveedor  */
    public abstract String getProvider();
    /** Id interno del proveedor: no cambia aunque el usuario cambie de nombre o email. */
    public abstract String getId();
    public abstract String getUsername();
    public abstract String getEmail();
    /** true solo si el proveedor garantiza que el email está verificado. */
    public abstract boolean isEmailVerified();
    public abstract String getName();
    public abstract String getAvatarUrl();

    public Map<String, Object> getAttributes() {
        return attributes;
    }

    protected String str(String key) {
        Object value = attributes.get(key);
        if (value == null) {
            return null;
        } else {
            return String.valueOf(value);
        }
    }
}

