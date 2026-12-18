package org.alixar.daw2.veterinaria.oauth2;

import java.util.Map;

public class GenericUserInfo extends OAuth2UserInfo {

    private final String provider;
    private final String principalName;

    public GenericUserInfo(String provider, String principalName, Map<String, Object> attributes) {
        super(attributes);
        this.provider = provider;
        this.principalName = principalName;
    }
    private String first(String... keys) {
        for (String key : keys) {
            String value = str(key);
            if (value != null && !value.isBlank()) return value;
        }
        return null;
    }
    @Override
    public String getProvider() {
        return provider;
    }
    @Override
    public String getId() {
        String id = first("id", "sub", "user_id");
        return id != null ? id : principalName;
    }
    @Override
    public String getUsername() {
        String username = first("username", "login", "preferred_username", "name");
        return username != null ? username : getEmail();
    }
    @Override
    public String getEmail() {
        return first("email");
    }
    @Override
    public boolean isEmailVerified() {
        return getEmail() != null && Boolean.parseBoolean(str("email_verified"));
    }
    @Override
    public String getName() {
        return first("name", "display_name", "global_name");
    }
    @Override
    public String getAvatarUrl() {
        return first("avatar_url", "picture", "avatar");
    }
}