package org.alixar.daw2.veterinaria.controller;

import org.alixar.daw2.veterinaria.entities.User;
import org.alixar.daw2.veterinaria.entities.UserIdentity;
import org.alixar.daw2.veterinaria.oauth2.OAuth2ProviderCatalog;
import org.alixar.daw2.veterinaria.services.OAuth2AccountService;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

import java.util.LinkedHashMap;
import java.util.Map;

/** Cuentas vinculadas: añadir y quitar proveedores de un usuario con sesión. */
@Controller
public class AccountController {

    public static final String LINKING_USER_ID = "LINKING_USER_ID";
    public static final String FLASH_OK = "ACCOUNTS_OK";
    public static final String FLASH_ERROR = "ACCOUNTS_ERROR";

    private final OAuth2AccountService accountService;
    private final OAuth2ProviderCatalog providerCatalog;

    public AccountController(OAuth2AccountService accountService, OAuth2ProviderCatalog providerCatalog) {
        this.accountService = accountService;
        this.providerCatalog = providerCatalog;
    }

    @GetMapping("/accounts")
    public String accounts(Authentication authentication, HttpSession session, Model model) {
        User user = accountService.findByIdentifier(authentication.getName()).orElseThrow();
        Map<String, UserIdentity> linked = new LinkedHashMap<>();
        for (UserIdentity identity : accountService.findIdentities(user.getId())) {
            linked.put(identity.getProvider(), identity);
        }
        model.addAttribute("providers", providerCatalog.getProviders());
        model.addAttribute("linked", linked);
        model.addAttribute("hasPassword", user.getPassword() != null && !user.getPassword().isBlank());
        // Mensajes de un solo uso que dejan los handlers
        for (String key : new String[]{FLASH_OK, FLASH_ERROR}) {
            Object value = session.getAttribute(key);
            if (value != null) {
                model.addAttribute(key.equals(FLASH_OK) ? "ok" : "error", value);
                session.removeAttribute(key);
            }
        }
        return "accounts";
    }

    /** Guarda en sesión el id del usuario y lanza el flujo OAuth2 normal con el proveedor. */
    @PostMapping("/accounts/link/{provider}")
    public String link(@PathVariable String provider, Authentication authentication, HttpSession session) {
        if (!providerCatalog.isActive(provider)) {
            session.setAttribute(FLASH_ERROR, "msg.oauth.error.generic");
            return "redirect:/accounts";
        }
        User user = accountService.findByIdentifier(authentication.getName()).orElseThrow();
        session.setAttribute(LINKING_USER_ID, user.getId());
        return "redirect:/oauth2/authorization/" + provider;
    }

    @PostMapping("/accounts/unlink/{identityId}")
    public String unlink(@PathVariable Long identityId, Authentication authentication, HttpSession session) {
        User user = accountService.findByIdentifier(authentication.getName()).orElseThrow();
        try {
            accountService.unlink(user.getId(), identityId);
            session.setAttribute(FLASH_OK, "msg.oauth.unlink.ok");
        } catch (IllegalStateException e) {
            session.setAttribute(FLASH_ERROR, e.getMessage());
        }
        return "redirect:/accounts";
    }
}

