package org.alixar.daw2.veterinaria;

import io.github.cdimascio.dotenv.Dotenv;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class VeterinariaApplication {

	public static void main(String[] args) {
		// Carga el .env ANTES de arrancar Spring para que spring.profiles.include vea OAUTH2_PROVIDERS
		Dotenv.configure()
				.ignoreIfMissing()
				.load()
				.entries()
				.forEach(e -> System.setProperty(e.getKey(), e.getValue()));

		SpringApplication.run(VeterinariaApplication.class, args);
	}

}