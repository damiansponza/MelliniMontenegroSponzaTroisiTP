
package DAOS_TP.presentacion.ciudades.provincias;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.hateoas.Link;
import org.springframework.hateoas.server.mvc.WebMvcLinkBuilder;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

import DAOS_TP.entidades.Provincia;
import DAOS_TP.excepciones.Excepcion;
import DAOS_TP.servicios.ProvinciaService;

/**
 * Recurso Provincias
 */
@RestController
@RequestMapping("/provincias")
@Tag(name = "Provincias", description = "Provincias")
public class ProvinciaRestController {

    @Autowired
    private ProvinciaService service;

    /**
     * Obtiene todas las provincias registradas en el sistema.
     */
    @GetMapping(produces = { MediaType.APPLICATION_JSON_VALUE })
    @Operation(summary = "Obtiene todas las provincias registradas")
    @ApiResponse(
        responseCode = "200",
        description = "Lista de provincias",
        content = @Content(
            mediaType = "application/json",
            schema = @Schema(implementation = ProvinciaResponseDTO.class)
        )
    )
    public ResponseEntity<List<ProvinciaResponseDTO>> getProvincias() throws Exception {

        List<Provincia> provincias = service.getAll();
        List<ProvinciaResponseDTO> dtos = new ArrayList<>();

        for (Provincia provincia : provincias) {
            dtos.add(buildResponseBody(provincia));
        }

        return new ResponseEntity<>(dtos, HttpStatus.OK);
    }

    /**
     * Obtiene una provincia a través de su ID.
     */
    @GetMapping(value = "/{id}", produces = { MediaType.APPLICATION_JSON_VALUE })
    @Operation(summary = "Obtiene una provincia a partir de su ID")
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Provincia encontrada",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = ProvinciaResponseDTO.class)
            )
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Provincia no encontrada",
            content = @Content()
        )
    })
    public ResponseEntity<ProvinciaResponseDTO> getById(@PathVariable Long id) throws Exception {

        Optional<Provincia> pojo = service.getById(id);

        if (pojo.isPresent()) {
            ProvinciaResponseDTO rta = buildResponseBody(pojo.get());
            return new ResponseEntity<>(rta, HttpStatus.OK);
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }

    // -------------------- MÉTODO AUXILIAR --------------------

    /**
     * Construye el DTO de respuesta con sus enlaces HATEOAS.
     */
    private ProvinciaResponseDTO buildResponseBody(Provincia pojo) throws Excepcion {

        try {
            ProvinciaResponseDTO dto = new ProvinciaResponseDTO(pojo);

            Link selfLink = WebMvcLinkBuilder
                    .linkTo(ProvinciaRestController.class)
                    .slash(pojo.getId())
                    .withSelfRel();

            dto.add(selfLink);

            return dto;

        } catch (Exception e) {
            throw new Excepcion(
                "Provincia",
                "Error al construir los enlaces HATEOAS: " + e.getMessage(),
                500
            );
        }
    }
}
