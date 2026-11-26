package DAOS_TP;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
/**
 * Damian Sponza -1natiagos@gmail.com
 * Elián Montenegro - elianmonte@gmail.com
 * Alejandro Troisi - troisi.alejandro@gmail.com
 * Pedro Antonio Melini - antoniomelini@hotmail.com
 */


@OpenAPIDefinition(
    info = @Info(
        title = "HogarYA API",
        version = "1.0",
        description = "API REST para gestión de alquileres, facturación, pagos e incidentes - DAOS 2026"
    )
)
@SpringBootApplication
public class MelliniMontenegroSponzaTroisiTpApplication {

	public static void main(String[] args) {
		SpringApplication.run(MelliniMontenegroSponzaTroisiTpApplication.class, args);
	}

}
