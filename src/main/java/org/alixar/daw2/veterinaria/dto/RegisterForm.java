package org.alixar.daw2.veterinaria.dto;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RegisterForm {

    @NotBlank(message = "El usuario no puede estar vacío")
    @Pattern(regexp = "^[a-zA-Z0-9._-]{3,50}$", message = "Entre 3 y 50 caracteres: letras, números, punto, guion y guion bajo")
    private String username;

    @NotBlank(message = "El email no puede estar vacío")
    @Email(message = "Email no válido")
    @Size(max = 100)
    private String email;

    @NotBlank(message = "El nombre no puede estar vacío")
    @Size(max = 50)
    private String firstName;

    @NotBlank(message = "Los apellidos no pueden estar vacíos")
    @Size(max = 50)
    private String lastName;

    @NotBlank(message = "La contraseña no puede estar vacía")
    @Size(min = 8, message = "La contraseña debe tener al menos 8 caracteres")
    private String password;

    @NotBlank(message = "Repite la contraseña")
    private String confirmPassword;
}