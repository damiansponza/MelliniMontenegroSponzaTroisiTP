
package DAOS_TP.presentacion.ciudades;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.hateoas.Link;
import org.springframework.hateoas.server.mvc.WebMvcLinkBuilder;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

import jakarta.validation.Valid;

import DAOS_TP.entidades.Ciudad;
import DAOS_TP.error.ErrorAtributo;
import DAOS_TP.excepciones.Excepcion;
import DAOS_TP.presentacion.ciudades.provincias.ProvinciaRestController;
import DAOS_TP.servicios.CiudadService;

@RestController
@RequestMapping(value = "/ciudades", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Ciudades", description = "Operaciones CRUD sobre ciudades")
public class CiudadRestController {

    @Autowired
    private CiudadService service;

    @GetMapping
    @Operation(summary = "Obtiene todos los registros de ciudades")
    public ResponseEntity<List<CiudadResponseDTO>> getCiudades() {

        List<CiudadResponseDTO> dtos = new ArrayList<>();

        for (Ciudad pojo : service.getAll()) {
            dtos.add(buildResponseBody(pojo));
        }

        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtiene una ciudad por su identificador")
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Ciudad encontrada",
            content = @Content(
                schema = @Schema(implementation = CiudadResponseDTO.class)
            )
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Ciudad no encontrada"
        )
    })
    public ResponseEntity<CiudadResponseDTO> getById(
            @PathVariable("id") Long id) throws Excepcion {

        Optional<Ciudad> pojo = service.getById(id);

        if (pojo.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(buildResponseBody(pojo.get()));
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Inserta una nueva ciudad")
    public ResponseEntity<Object> insertar(
            @Valid @RequestBody CiudadDTO dto,
            BindingResult result) throws Exception {

        if (result.hasErrors()) {
            return ResponseEntity.badRequest()
                    .body(formatearErrores(result));
        }

        Long id = service.insert(dto);

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(id)
                .toUri();

        return ResponseEntity.created(location).build();
    }

    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Actualiza una ciudad")
    public ResponseEntity<Object> actualizar(
            @Valid @RequestBody CiudadDTO dto,
            BindingResult result,
            @PathVariable("id") Long id) throws Exception {

        if (result.hasErrors()) {
            return ResponseEntity.badRequest()
                    .body(formatearErrores(result));
        }

        return ResponseEntity.ok(
                buildResponseBody(service.update(dto, id))
        );
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Elimina una ciudad")
    public ResponseEntity<Void> eliminar(
            @PathVariable("id") Long id) throws Excepcion {

        service.delete(id);

        return ResponseEntity.noContent().build();
    }

    private CiudadResponseDTO buildResponseBody(Ciudad pojo) {

        CiudadResponseDTO dto = new CiudadResponseDTO(pojo);

        Link selfLink = WebMvcLinkBuilder.linkTo(CiudadRestController.class)
                .slash(pojo.getId())
                .withSelfRel();

        dto.add(selfLink);

        if (pojo.getProvincia() != null) {
            dto.add(WebMvcLinkBuilder.linkTo(ProvinciaRestController.class)
                    .slash(pojo.getProvincia().getId())
                    .withRel("provincia"));
        }

        return dto;
    }

    private List<ErrorAtributo> formatearErrores(BindingResult result) {

        List<ErrorAtributo> respuesta = new ArrayList<>();

        for (FieldError error : result.getFieldErrors()) {
            respuesta.add(new ErrorAtributo(
                    error.getField(),
                    error.getDefaultMessage()
            ));
        }

        return respuesta;
    }
}
