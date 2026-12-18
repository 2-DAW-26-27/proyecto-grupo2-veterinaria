package org.alixar.daw2.veterinaria.controller;

import org.alixar.daw2.veterinaria.dto.OAuth2RegisterForm;
import org.alixar.daw2.veterinaria.dto.RegisterForm;
import org.alixar.daw2.veterinaria.entities.User;
import org.alixar.daw2.veterinaria.oauth2.PendingOAuth2Registration;
import org.alixar.daw2.veterinaria.services.SignInService;
import org.alixar.daw2.veterinaria.services.UserRegistrationService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class RegistrationController {

    public static final String PENDING_REGISTRATION = "PENDING_OAUTH2_REGISTRATION";

    private final UserRegistrationService registrationService;
    private final SignInService signInService;

    public RegistrationController(UserRegistrationService registrationService, SignInService signInService) {
        this.registrationService = registrationService;
        this.signInService = signInService;
    }


    @GetMapping("/register")
    public String registerForm(Model model) {
        model.addAttribute("registerForm", new RegisterForm());
        return "register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("registerForm") RegisterForm form, BindingResult result) {
        if (form.getPassword() != null && !form.getPassword().equals(form.getConfirmPassword())) {
            result.rejectValue("confirmPassword", "mismatch", "Las contraseñas no coinciden");
        }
        if (form.getUsername() != null && registrationService.usernameExists(form.getUsername())) {
            result.rejectValue("username", "exists", "Ese nombre de usuario ya existe");
        }
        if (registrationService.emailExists(form.getEmail())) {
            result.rejectValue("email", "exists", "Ese email ya está registrado");
        }
        if (result.hasErrors()) {
            return "register";
        }
        registrationService.registerWithPassword(form);
        return "redirect:/login?registered";
    }


    @GetMapping("/register/oauth2")
    public String registerOAuth2Form(HttpSession session, Model model) {
        PendingOAuth2Registration pending = (PendingOAuth2Registration) session.getAttribute(PENDING_REGISTRATION);
        if (pending == null) {
            return "redirect:/login";
        }
        OAuth2RegisterForm form = new OAuth2RegisterForm();
        form.setUsername(registrationService.proposeUsername(pending.username()));
        form.setEmail(pending.email());
        String[] names = splitName(pending.name(), form.getUsername());
        form.setFirstName(names[0]);
        form.setLastName(names[1]);
        model.addAttribute("oauth2RegisterForm", form);
        model.addAttribute("pending", pending);
        return "register-oauth2";
    }

    @PostMapping("/register/oauth2")
    public String registerOAuth2(@Valid @ModelAttribute("oauth2RegisterForm") OAuth2RegisterForm form,
                                 BindingResult result, HttpSession session, Model model,
                                 HttpServletRequest request, HttpServletResponse response) {
        PendingOAuth2Registration pending = (PendingOAuth2Registration) session.getAttribute(PENDING_REGISTRATION);
        if (pending == null) {
            return "redirect:/login";
        }
        model.addAttribute("pending", pending);
        if (form.getUsername() != null && registrationService.usernameExists(form.getUsername())) {
            result.rejectValue("username", "exists", "Ese nombre de usuario ya existe");
        }
        String email = pending.emailVerified() ? pending.email() : form.getEmail();
        if (registrationService.emailExists(email)) {
            result.rejectValue("email", "exists", "Ese email ya está registrado");
        }
        if (result.hasErrors()) {
            return "register-oauth2";
        }
        User user = registrationService.registerWithProvider(pending, form);
        session.removeAttribute(PENDING_REGISTRATION);
        UserDetails userDetails = signInService.load(user.getUsername());
        signInService.signIn(userDetails, request, response);
        return "redirect:/";
    }

    /** Divide el nombre completo del proveedor en nombre y apellidos (columnas NOT NULL en users). */
    private String[] splitName(String fullName, String fallback) {
        if (fullName == null || fullName.isBlank()) {
            return new String[]{fallback, "-"};
        }
        String name = fullName.trim();
        int space = name.indexOf(' ');
        String first = space > 0 ? name.substring(0, space) : name;
        String last = space > 0 ? name.substring(space + 1).trim() : "-";
        return new String[]{first.length() > 50 ? first.substring(0, 50) : first,
                last.length() > 50 ? last.substring(0, 50) : last};
    }
}

