-- Crear tabla para los consultorios
CREATE TABLE IF NOT EXISTS consultorio (
    id INT AUTO_INCREMENT PRIMARY KEY,
    numero INT NOT NULL UNIQUE,
    tieneQuirofano BOOLEAN NOT NULL DEFAULT FALSE
);

-- Crear tabla para los veterinarios
CREATE TABLE IF NOT EXISTS veterinario (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL UNIQUE,
    aniosExperiencia INT NOT NULL CHECK (aniosExperiencia >= 0),
    fechaAlta DATE NOT NULL,
    consultorio_id INT NOT NULL UNIQUE,
    FOREIGN KEY (consultorio_id) REFERENCES consultorio(id)
);

-- Crear tabla para las mascotas
CREATE TABLE IF NOT EXISTS mascota (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    foto VARCHAR(255),
    fechaNacimiento DATE NOT NULL
);

-- Crear tabla para las fichas clínicas
CREATE TABLE IF NOT EXISTS fichaClinica (
    id INT AUTO_INCREMENT PRIMARY KEY,
    vacunada BOOLEAN NOT NULL DEFAULT FALSE,
    fechaUltimaRevision DATE NOT NULL,
    mascota_id INT NOT NULL UNIQUE,
    FOREIGN KEY (mascota_id) REFERENCES mascota(id)
);

-- Crear tabla para los tratamientos
CREATE TABLE IF NOT EXISTS tratamiento (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL UNIQUE,
    precioEuros INT NOT NULL CHECK (precioEuros > 0),
    requiereReceta BOOLEAN NOT NULL DEFAULT FALSE
);

-- Crear tabla para las consultas
CREATE TABLE IF NOT EXISTS consulta (
    id INT AUTO_INCREMENT PRIMARY KEY,
    fechaHora DATETIME NOT NULL,
    duracionMinutos INT NOT NULL CHECK (duracionMinutos > 0),
    urgente BOOLEAN NOT NULL DEFAULT FALSE,
    mascota_id INT NOT NULL,
    veterinario_id INT NOT NULL,
    FOREIGN KEY (mascota_id) REFERENCES mascota(id),
    FOREIGN KEY (veterinario_id) REFERENCES veterinario(id)
);

-- Tabla intermedia Consulta <-> Tratamiento
CREATE TABLE IF NOT EXISTS consulta_tratamiento (
    consulta_id INT NOT NULL,
    tratamiento_id INT NOT NULL,
    PRIMARY KEY (consulta_id, tratamiento_id),
    FOREIGN KEY (consulta_id) REFERENCES consulta(id),
    FOREIGN KEY (tratamiento_id) REFERENCES tratamiento(id)
);

-- Crear tabla para los usuarios que inician sesion (login con email y contraseña)
CREATE TABLE IF NOT EXISTS users (
                                     id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                     username VARCHAR(50) NOT NULL UNIQUE,
                                     email VARCHAR(100) NOT NULL UNIQUE,
                                     password VARCHAR(100)  NULL,
                                     enabled BOOLEAN NOT NULL,
                                     first_name VARCHAR(50) NOT NULL,
                                     last_name VARCHAR(50) NOT NULL,
                                     created_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                                     last_modified_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                                     last_password_change_date TIMESTAMP NULL
);

-- Crear tabla para los roles
CREATE TABLE IF NOT EXISTS roles (
                                     id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                     name VARCHAR(50) NOT NULL UNIQUE
);

-- Tabla intermedia User <-> Role
CREATE TABLE IF NOT EXISTS user_roles (
     user_id BIGINT NOT NULL,
     role_id BIGINT NOT NULL,
     PRIMARY KEY (user_id, role_id),
     FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
     FOREIGN KEY (role_id) REFERENCES roles(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS user_identities (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    provider VARCHAR(30) NOT NULL,
    provider_user_id VARCHAR(100) NOT NULL,
    provider_username VARCHAR(100),
    email VARCHAR(150),
    avatar_url VARCHAR(500),
    linked_at TIMESTAMP NULL,
    last_login_at TIMESTAMP NULL,
    user_id BIGINT NOT NULL,
    UNIQUE KEY uk_provider_user (provider, provider_user_id),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
    );
