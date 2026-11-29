package DAOS_TP.presentacion.ciudades.publicaciones;

import java.util.List;

import org.springframework.hateoas.Link;
import org.springframework.hateoas.server.mvc.WebMvcLinkBuilder;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

import DAOS_TP.entidades.Publicacion;
import DAOS_TP.error.ErrorAtributo;
import DAOS_TP.excepciones.Excepcion;
import DAOS_TP.presentacion.ciudades.propiedades.PropiedadControlador;
import DAOS_TP.servicios.PublicacionService;

@RestController
@RequestMapping(value = "/publicaciones", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Publicaciones", description = "Publicaciones de propiedades en alquiler")
public class PublicacionControlador {

    private final PublicacionService service;

    public PublicacionControlador(PublicacionService service) {
        this.service = service;
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Publica una propiedad",
            description = "La publicación se registra con la fecha actual y el estado ACTIVA.")
    @ApiResponse(responseCode = "201", description = "Publicación registrada",
            content = @Content(schema = @Schema(implementation = PublicacionResponseDTO.class)))
    public ResponseEntity<Object> registrar(
            @Valid @RequestBody PublicacionDTO dto, BindingResult result) throws Excepcion {
        if (result.hasErrors()) {
            List<ErrorAtributo> errores = result.getFieldErrors().stream()
                    .map(error -> new ErrorAtributo(error.getField(), error.getDefaultMessage()))
                    .toList();
            return ResponseEntity.badRequest().body(errores);
        }

        Publicacion publicacion = service.registrar(dto);
        PublicacionResponseDTO respuesta = buildResponseBody(publicacion);
        return ResponseEntity.created(respuesta.getRequiredLink("self").toUri()).body(respuesta);
    }

    @GetMapping
    @Operation(summary = "Lista todas las publicaciones")
    public ResponseEntity<List<PublicacionResponseDTO>> getAll() {
        List<PublicacionResponseDTO> publicaciones = service.getAll().stream()
                .map(this::buildResponseBody)
                .toList();
        return ResponseEntity.ok(publicaciones);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consulta una publicación por su identificador")
    public ResponseEntity<PublicacionResponseDTO> getById(@PathVariable Long id) throws Excepcion {
        return ResponseEntity.ok(buildResponseBody(service.getById(id)));
    }

    @PatchMapping("/{id}/estado")
    @Operation(summary = "Cambia el estado de una publicación",
            description = "Permite pausar, reactivar o finalizar una publicación. FINALIZADA es un estado terminal.")
    public ResponseEntity<PublicacionResponseDTO> cambiarEstado(
            @PathVariable Long id, @RequestParam Publicacion.Estado estado) throws Excepcion {
        return ResponseEntity.ok(buildResponseBody(service.cambiarEstado(id, estado)));
    }

    private PublicacionResponseDTO buildResponseBody(Publicacion publicacion) {
        PublicacionResponseDTO dto = new PublicacionResponseDTO(publicacion);
        Link self = WebMvcLinkBuilder.linkTo(PublicacionControlador.class)
                .slash(dto.getId())
                .withSelfRel();
        Link propiedad = WebMvcLinkBuilder.linkTo(PropiedadControlador.class)
                .slash(dto.getIdPropiedad())
                .withRel("propiedad");
        dto.add(self, propiedad);
        return dto;
    }
}
