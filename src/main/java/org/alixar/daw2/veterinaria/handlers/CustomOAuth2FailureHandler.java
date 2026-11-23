package org.alixar.daw2.veterinaria.handlers;

import org.alixar.daw2.veterinaria.controller.AccountController;
import org.alixar.daw2.veterinaria.controller.LoginController;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

/** Falla el flujo: el usuario cancela (access_denied), credenciales del .env incorrectas, usuario deshabilitado... */
@Component
public class CustomOAuth2FailureHandler implements AuthenticationFailureHandler {

    private static final Logger logger = LoggerFactory.getLogger(CustomOAuth2FailureHandler.class);

    @Override
    public void onAuthenticationFailure(HttpServletRequest request, HttpServletResponse response,
                                        AuthenticationException exception) throws IOException {
        logger.warn("Fallo en el inicio de sesión OAuth2: {}", exception.getMessage());

        String messageKey = "msg.oauth.error.generic";
        if (exception instanceof DisabledException) {
            messageKey = "msg.oauth.error.user_disabled";
        } else if (exception instanceof OAuth2AuthenticationException oauthEx
                && "access_denied".equals(oauthEx.getError().getErrorCode())) {
            messageKey = "msg.oauth.error.access_denied";
        }
        HttpSession session = request.getSession(false);

        // Si el usuario estaba vinculando una cuenta y cancela, conserva su sesión y vuelve a Cuentas vinculadas
        if (session != null && session.getAttribute(AccountController.LINKING_USER_ID) != null) {
            session.removeAttribute(AccountController.LINKING_USER_ID);
            session.setAttribute(AccountController.FLASH_ERROR, messageKey);
            response.sendRedirect(request.getContextPath() + "/accounts");
            return;
        }

        // Resto de casos: limpia el contexto, invalida la sesión y vuelve al login con el mensaje de error
        SecurityContextHolder.clearContext();
        if (session != null) {
            session.invalidate();
        }
        request.getSession(true).setAttribute(LoginController.LOGIN_ERROR, messageKey);
        response.sendRedirect(request.getContextPath() + "/login?error");
    }
}
