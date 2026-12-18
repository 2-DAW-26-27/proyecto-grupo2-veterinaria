package org.alixar.daw2.veterinaria.config;

import org.alixar.daw2.veterinaria.handlers.CustomOAuth2FailureHandler;
import org.alixar.daw2.veterinaria.handlers.CustomOAuth2SuccessHandler;
import org.alixar.daw2.veterinaria.services.CustomUserDetailsService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Configura la seguridad de la aplicación, definiendo autenticación y
 * autorización para los diferentes roles de usuario, y gestionando la
 * política de sesiones.
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true) // Activa la seguridad basada en métodos (@PreAuthorize)
public class SecurityConfig {
    private static final Logger logger = LoggerFactory.getLogger(SecurityConfig.class);

    @Autowired
    private CustomUserDetailsService userDetailsService;
    @Autowired
    private CustomOAuth2SuccessHandler customOAuth2SuccessHandler;
    @Autowired
    private CustomOAuth2FailureHandler customOAuth2FailureHandler;

    /**
     * Configura el filtro de seguridad para las solicitudes HTTP, especificando
     * las rutas permitidas y los roles necesarios para acceder a cada una.
     *
     * @param http instancia de {@link HttpSecurity} para configurar la seguridad.
     * @return una instancia de {@link SecurityFilterChain} con la configuración de seguridad.
     * @throws Exception si ocurre un error en la configuración de seguridad.
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        logger.info("Entrando en el método securityFilterChain");
        http
                .authorizeHttpRequests(auth -> {
                    logger.debug("Configurando autorización de solicitudes HTTP");
                    auth
                            // Acceso anónimo: inicio, login, páginas de error y recursos estáticos
                            .requestMatchers("/", "/login", "/error","/register", "/register/oauth2", "/css/**", "/js/**", "/images/**").permitAll()
                            // Solo ADMIN: gestión de veterinarios y consultorios
                            .requestMatchers("/vets/**", "/offices/**").hasRole("ADMIN")
                            // ADMIN y VETERINARIO: datos clínicos
                            .requestMatchers("/clinical-records/**", "/treatments/**").hasAnyRole("ADMIN", "VETERINARIO")
                            // Cualquier usuario con rol: mascotas y consultas
                            .requestMatchers("/pets/**", "/consultations/**").hasAnyRole("ADMIN", "VETERINARIO", "USER")
                            // Cualquier otra solicitud requiere autenticación
                            .anyRequest().authenticated();
                })
                .formLogin(form -> {
                    logger.debug("Configurando formulario de inicio de sesión");
                    form
                            .loginPage("/login")
                            .usernameParameter("email") // El campo del formulario se llama "email" (por defecto sería "username")
                            .defaultSuccessUrl("/")
                            .permitAll();
                })
                .oauth2Login(oauth2 -> oauth2
                        .loginPage("/login")
                        .successHandler(customOAuth2SuccessHandler)
                        .failureHandler(customOAuth2FailureHandler))
                .logout(logout -> logout
                        .logoutSuccessUrl("/login?logout")
                        .permitAll())
                .sessionManagement(session -> {
                    logger.debug("Configurando política de gestión de sesiones");
                    session.sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED); // Usa sesiones cuando sea necesario
                });
        logger.info("Saliendo del método securityFilterChain");
        return http.build();
    }

    /**
     * Configura el proveedor de autenticación para usar el servicio de detalles
     * de usuario personalizado (que lee de la base de datos) y el codificador de contraseñas.
     *
     * @return una instancia de {@link DaoAuthenticationProvider} para la autenticación.
     */
    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider(userDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }

    /**
     * Configura el codificador de contraseñas utilizando BCrypt.
     *
     * @return una instancia de {@link PasswordEncoder} que utiliza BCrypt.
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        logger.info("Entrando en el método passwordEncoder");
        PasswordEncoder encoder = new BCryptPasswordEncoder();
        logger.info("Saliendo del método passwordEncoder");
        return encoder;
    }
}

