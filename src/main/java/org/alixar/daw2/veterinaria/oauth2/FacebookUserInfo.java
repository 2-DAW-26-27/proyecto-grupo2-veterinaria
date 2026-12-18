package org.alixar.daw2.veterinaria.oauth2;

import java.util.Map;

public class FacebookUserInfo extends OAuth2UserInfo {

    public FacebookUserInfo(Map<String, Object> attributes) {
        super(attributes);
    }

    @Override
    public String getProvider() {
        return "facebook";
    }
    @Override
    public String getId() {
        return str("id");
    }
    @Override
    public String getUsername() {
        String name = getName();
        if (name != null && !name.isBlank()) {
            return name;
        }
        String email = getEmail();
        if (email != null && email.contains("@")) {
            return email.substring(0, email.indexOf('@'));
        }
        return getId();
    }
    @Override
    public String getEmail() {
        return str("email");
    }
    @Override
    public boolean isEmailVerified() {
        Object verified = attributes.get("email_verified");
        if (verified instanceof Boolean b) {
            return b && getEmail() != null && !getEmail().isBlank();
        }
        return false;
    }
    @Override
    public String getName() {
        return str("name");
    }
    @Override
    public String getAvatarUrl() {
        Object picture = attributes.get("picture");
        if (picture instanceof Map<?, ?> pictureMap) {
            Object data = pictureMap.get("data");
            if (data instanceof Map<?, ?> dataMap && dataMap.get("url") != null) {
                return String.valueOf(dataMap.get("url"));
            }
        }
        String id = getId();
        if (id != null && !id.isBlank()) {
            return "https://graph.facebook.com/" + id + "/picture?type=large";
        }
        return null;
    }
}
