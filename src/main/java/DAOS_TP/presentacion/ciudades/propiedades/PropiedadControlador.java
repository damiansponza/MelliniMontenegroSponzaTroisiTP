
package DAOS_TP.presentacion.ciudades.propiedades;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.hateoas.Link;
import org.springframework.hateoas.server.mvc.WebMvcLinkBuilder;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import jakarta.validation.Valid;

import DAOS_TP.entidades.Propiedad;
import DAOS_TP.error.ErrorAtributo;
import DAOS_TP.excepciones.Excepcion;
import DAOS_TP.servicios.PropiedadService;

/**
 * @author Damian Sponza
 */
@RestController
@RequestMapping(value = "/propiedades", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Propiedades", description = "Operaciones sobre propiedades inmobiliarias")
public class PropiedadControlador {

    @Autowired
    private PropiedadService service;

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Registra una nueva propiedad")
    public ResponseEntity<Object> crear(
            @Valid @RequestBody PropiedadDTO dto,
            BindingResult result) throws Excepcion {

        if (result.hasErrors()) {
            return ResponseEntity.badRequest()
                    .body(formatearErrores(result));
        }

        Long id = service.insert(dto);

        Propiedad propiedad = service.getById(id)
                .orElseThrow(() -> new Excepcion(
                        "id",
                        "No se pudo recuperar la propiedad creada.",
                        404
                ));

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(id)
                .toUri();

        return ResponseEntity.created(location)
                .body(buildResponseBody(propiedad));
    }

    @GetMapping
    @Operation(summary = "Obtiene todas las propiedades")
    public ResponseEntity<List<PropiedadResponseDTO>> getAll() {

        List<Propiedad> propiedades = service.getAll();

        List<PropiedadResponseDTO> dtos = new ArrayList<>();

        for (Propiedad propiedad : propiedades) {
            dtos.add(buildResponseBody(propiedad));
        }

        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consulta una propiedad por su identificador")
    public ResponseEntity<PropiedadResponseDTO> getById(
            @PathVariable Long id) throws Excepcion {

        Propiedad propiedad = service.getById(id)
                .orElseThrow(() -> new Excepcion(
                        "id",
                        "No se encuentra la propiedad indicada.",
                        404
                ));

        return ResponseEntity.ok(buildResponseBody(propiedad));
    }

    @PatchMapping("/{id}/estado")
    @Operation(summary = "Cambia el estado de una propiedad")
    public ResponseEntity<PropiedadResponseDTO> cambiarEstado(
            @PathVariable Long id,
            @RequestParam Propiedad.EstadoDisponibilidad estado)
            throws Excepcion {

        Propiedad propiedad = service.cambiarEstado(id, estado);

        return ResponseEntity.ok(buildResponseBody(propiedad));
    }

    private PropiedadResponseDTO buildResponseBody(Propiedad propiedad) {

        PropiedadResponseDTO dto = new PropiedadResponseDTO(propiedad);

        Link selfLink = WebMvcLinkBuilder
                .linkTo(PropiedadControlador.class)
                .slash(propiedad.getId())
                .withSelfRel();

        dto.add(selfLink);

        if (propiedad.getCiudad() != null) {

            String ciudadHref = ServletUriComponentsBuilder
                    .fromCurrentContextPath()
                    .path("/ciudades/{id}")
                    .buildAndExpand(propiedad.getCiudad().getId())
                    .toUriString();

            dto.add(Link.of(ciudadHref).withRel("ciudad"));
        }

        if (propiedad.getPropietario() != null) {

            String propietarioHref = ServletUriComponentsBuilder
                    .fromCurrentContextPath()
                    .path("/personas/{dni}")
                    .buildAndExpand(propiedad.getPropietario().getDni())
                    .toUriString();

            dto.add(Link.of(propietarioHref).withRel("propietario"));
        }

        return dto;
    }

    private List<ErrorAtributo> formatearErrores(BindingResult result) {

        List<ErrorAtributo> respuesta = new ArrayList<>();

        for (var error : result.getFieldErrors()) {
            respuesta.add(new ErrorAtributo(
                    error.getField(),
                    error.getDefaultMessage()
            ));
        }

        return respuesta;
    }
}
