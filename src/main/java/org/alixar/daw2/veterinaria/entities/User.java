package org.alixar.daw2.veterinaria.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * La clase `User` representa un usuario que puede iniciar sesión en la aplicación.
 * Se identifica con su email y su contraseña.
 * Incluye campos de auditoría (fecha de creación, de última modificación y del
 * último cambio de contraseña) y una relación muchos a muchos con `Role`.
 */
@Entity // Marca esta clase como una entidad JPA.
@Table(name = "users") // Nombre de la tabla asociada a esta entidad.
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString(exclude = {"roles", "password"}) // Evita recursión y que la contraseña aparezca en los logs.
@EqualsAndHashCode(exclude = "roles") // Evita la recursión infinita en equals y hashCode.
@EntityListeners(AuditingEntityListener.class) // Habilita las anotaciones de auditoría.
public class User {

    // Identificador único del usuario. Es autogenerado y clave primaria.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotEmpty(message = "{msg.user.username.notEmpty}")
    @Size(max = 50)
    @Column(name = "username", nullable = false, unique = true, length = 50)
    private String username;

    // Email del usuario. Se usa como "nombre de usuario" en el login (obligatorio y único).
    @NotEmpty(message = "{msg.user.email.notEmpty}")
    @Email(message = "{msg.user.email.invalid}")
    @Size(max = 100, message = "{msg.user.email.size}")
    @Column(name = "email", nullable = false, unique = true, length = 100)
    private String email;

    // Contraseña cifrada con BCrypt.
    @Column(name = "password")
    private String password;

    // Indica si el usuario está habilitado para iniciar sesión.
    @Column(name = "enabled", nullable = false)
    private boolean enabled;

    // Nombre del usuario.
    @NotEmpty(message = "{msg.user.firstName.notEmpty}")
    @Size(max = 50, message = "{msg.user.firstName.size}")
    @Column(name = "first_name", nullable = false, length = 50)
    private String firstName;

    // Apellidos del usuario.
    @NotEmpty(message = "{msg.user.lastName.notEmpty}")
    @Size(max = 50, message = "{msg.user.lastName.size}")
    @Column(name = "last_name", nullable = false, length = 50)
    private String lastName;

    // Fecha de creación del registro.
    @CreatedDate
    @Column(name = "created_date", updatable = false)
    private LocalDateTime createdDate;

    // Fecha de última modificación del registro.
    @LastModifiedDate
    @Column(name = "last_modified_date")
    private LocalDateTime lastModifiedDate;

    // Fecha del último cambio de contraseña.
    @Column(name = "last_password_change_date")
    private LocalDateTime lastPasswordChangeDate;

    // Relación muchos a muchos con `Role`.
    // EAGER para que los roles se carguen junto con el usuario al hacer login.
    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "user_roles",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "role_id")
    )
    private Set<Role> roles = new HashSet<>();
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("provider ASC")
    private List<UserIdentity> identities = new ArrayList<>();

    /**
     * Establece la contraseña del usuario y actualiza la fecha del último cambio de contraseña.
     *
     * @param password Nueva contraseña ya cifrada.
     */
    public void setPassword(String password) {
        this.password = password;
        this.lastPasswordChangeDate = LocalDateTime.now();
    }
}
