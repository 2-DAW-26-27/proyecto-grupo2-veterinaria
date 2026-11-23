package org.alixar.daw2.veterinaria.handlers;

import org.alixar.daw2.veterinaria.controller.AccountController;
import org.alixar.daw2.veterinaria.controller.LoginController;
import org.alixar.daw2.veterinaria.controller.RegistrationController;
import org.alixar.daw2.veterinaria.entities.User;
import org.alixar.daw2.veterinaria.oauth2.OAuth2UserInfo;
import org.alixar.daw2.veterinaria.oauth2.OAuth2UserInfoFactory;
import org.alixar.daw2.veterinaria.oauth2.PendingOAuth2Registration;
import org.alixar.daw2.veterinaria.services.OAuth2AccountService;
import org.alixar.daw2.veterinaria.services.SignInService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import java.io.IOException;
import java.util.Optional;

/** Punto de decisión de todos los proveedores: vincular cuenta, iniciar sesión o completar el registro. */
@Component
public class CustomOAuth2SuccessHandler implements AuthenticationSuccessHandler {

    private final OAuth2AccountService accountService;
    private final SignInService signInService;

    public CustomOAuth2SuccessHandler(OAuth2AccountService accountService, SignInService signInService) {
        this.accountService = accountService;
        this.signInService = signInService;
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                        Authentication authentication) throws IOException {
        OAuth2AuthenticationToken token = (OAuth2AuthenticationToken) authentication;
        String provider = token.getAuthorizedClientRegistrationId();
        OAuth2UserInfo info = OAuth2UserInfoFactory.from(provider, token.getPrincipal());
        HttpSession session = request.getSession();

        // Caso A: el usuario ya tenía sesión y está vinculando una cuenta
        Long linkingUserId = (Long) session.getAttribute(AccountController.LINKING_USER_ID);
        if (linkingUserId != null) {
            session.removeAttribute(AccountController.LINKING_USER_ID);
            try {
                accountService.link(linkingUserId, info);
                session.setAttribute(AccountController.FLASH_OK, "msg.oauth.link.ok");
            } catch (IllegalStateException e) {
                session.setAttribute(AccountController.FLASH_ERROR, e.getMessage());
            }
            // Se devuelve la sesión al usuario que estaba vinculando
            Optional<User> linking = accountService.findUser(linkingUserId);
            if (linking.isPresent()) {
                UserDetails userDetails = signInService.load(linking.get().getUsername());
                signInService.signIn(userDetails, request, response);
                response.sendRedirect(request.getContextPath() + "/accounts");
            } else {
                signInService.signOut(request, response);
                response.sendRedirect(request.getContextPath() + "/login");
            }
            return;
        }
        Optional<User> user = accountService.resolveUser(info);
        // Caso C: cuenta no registrada -> completar el registro
        if (user.isEmpty()) {
            signInService.signOut(request, response);
            session.setAttribute(RegistrationController.PENDING_REGISTRATION, PendingOAuth2Registration.from(info));
            response.sendRedirect(request.getContextPath() + "/register/oauth2");
            return;
        }
        // Usuario deshabilitado
        if (!user.get().isEnabled()) {
            signInService.signOut(request, response);
            session.setAttribute(LoginController.LOGIN_ERROR, "msg.oauth.error.user_disabled");
            response.sendRedirect(request.getContextPath() + "/login?error");
            return;
        }
        // Caso B: login normal como el usuario local, con sus roles
        UserDetails userDetails = signInService.load(user.get().getUsername());
        signInService.signIn(userDetails, request, response);
        response.sendRedirect(request.getContextPath() + "/");
    }
}

