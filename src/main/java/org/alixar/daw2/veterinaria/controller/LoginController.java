package org.alixar.daw2.veterinaria.controller;

import jakarta.servlet.http.HttpSession;
import org.alixar.daw2.veterinaria.oauth2.OAuth2ProviderCatalog;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class LoginController {

    /** Clave de sesión donde los handlers OAuth2 dejan la clave i18n del error (un solo uso). */
    public static final String LOGIN_ERROR = "LOGIN_ERROR";
    private final OAuth2ProviderCatalog providerCatalog;

    public LoginController(OAuth2ProviderCatalog providerCatalog) {
        this.providerCatalog = providerCatalog;
    }

    @GetMapping("/login")
    public String login(HttpSession session, Model model) {
        model.addAttribute("providers", providerCatalog.getProviders());
        Object error = session.getAttribute(LOGIN_ERROR);
        if (error != null) {
            model.addAttribute("oauthError", error);
            session.removeAttribute(LOGIN_ERROR);
        }
        return "login";
    }
}

