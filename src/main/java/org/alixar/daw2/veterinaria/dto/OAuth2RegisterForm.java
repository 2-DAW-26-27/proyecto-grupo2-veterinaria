package org.alixar.daw2.veterinaria.dto;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class OAuth2RegisterForm {

    @NotBlank(message = "El usuario no puede estar vacío")
    @Pattern(regexp = "^[a-zA-Z0-9._-]{3,50}$", message = "Entre 3 y 50 caracteres: letras, números, punto, guion y guion bajo")
    private String username;

    @Email(message = "Email no válido")
    @Size(max = 100)
    private String email;

    @NotBlank(message = "El nombre no puede estar vacío")
    @Size(max = 50)
    private String firstName;

    @NotBlank(message = "Los apellidos no pueden estar vacíos")
    @Size(max = 50)
    private String lastName;
}
