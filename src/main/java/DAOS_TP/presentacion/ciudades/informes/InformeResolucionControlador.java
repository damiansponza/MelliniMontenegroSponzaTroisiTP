package DAOS_TP.presentacion.ciudades.informes;

import java.util.List;

import org.springframework.hateoas.Link;
import org.springframework.hateoas.server.mvc.WebMvcLinkBuilder;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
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

import DAOS_TP.entidades.InformeResolucion;
import DAOS_TP.error.ErrorAtributo;
import DAOS_TP.excepciones.Excepcion;
import DAOS_TP.presentacion.ciudades.incidentes.IncidenteControlador;
import DAOS_TP.servicios.InformeResolucionService;

@RestController
@RequestMapping(value = "/informes-resolucion", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Informes de resolución", description = "Resolución de incidentes de mantenimiento")
public class InformeResolucionControlador {

    private final InformeResolucionService service;

    public InformeResolucionControlador(InformeResolucionService service) {
        this.service = service;
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Registra un informe y resuelve el incidente",
            description = "El incidente debe estar EN_PROCESO. La fecha y hora de resolución se generan en el servidor.")
    @ApiResponse(responseCode = "201", description = "Informe creado e incidente resuelto",
            content = @Content(schema = @Schema(implementation = InformeResolucionResponseDTO.class)))
    public ResponseEntity<Object> registrar(
            @Valid @RequestBody InformeResolucionDTO dto, BindingResult result) throws Excepcion {
        if (result.hasErrors()) {
            List<ErrorAtributo> errores = result.getFieldErrors().stream()
                    .map(error -> new ErrorAtributo(error.getField(), error.getDefaultMessage()))
                    .toList();
            return ResponseEntity.badRequest().body(errores);
        }

        InformeResolucionResponseDTO respuesta = buildResponseBody(service.registrar(dto));
        return ResponseEntity.created(respuesta.getRequiredLink("self").toUri()).body(respuesta);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consulta un informe por su identificador")
    public ResponseEntity<InformeResolucionResponseDTO> getById(@PathVariable Long id) throws Excepcion {
        return ResponseEntity.ok(buildResponseBody(service.getById(id)));
    }

    @GetMapping
    @Operation(summary = "Lista los informes y permite filtrarlos por incidente")
    public ResponseEntity<List<InformeResolucionResponseDTO>> buscar(
            @RequestParam(required = false) Long incidenteId) {
        return ResponseEntity.ok(service.buscar(incidenteId).stream().map(this::buildResponseBody).toList());
    }

    private InformeResolucionResponseDTO buildResponseBody(InformeResolucion informe) {
        InformeResolucionResponseDTO dto = new InformeResolucionResponseDTO(informe);
        Link self = WebMvcLinkBuilder.linkTo(InformeResolucionControlador.class)
                .slash(dto.getId())
                .withSelfRel();
        Link incidente = WebMvcLinkBuilder.linkTo(IncidenteControlador.class)
                .slash(dto.getIncidenteId())
                .withRel("incidente");
        dto.add(self, incidente);
        return dto;
    }
}
