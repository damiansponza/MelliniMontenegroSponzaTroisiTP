package DAOS_TP.presentacion.ciudades.incidentes;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.hateoas.CollectionModel;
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
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import jakarta.validation.Valid;

import DAOS_TP.entidades.HistorialEstadoIncidente;
import DAOS_TP.entidades.Incidente;
import DAOS_TP.error.ErrorAtributo;
import DAOS_TP.excepciones.Excepcion;
import DAOS_TP.presentacion.ciudades.contratos.ContratoRestController;
import DAOS_TP.servicios.IncidenteService;

@RestController
@RequestMapping(value = "/incidentes", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Incidentes", description = "Operaciones sobre incidentes de mantenimiento")
public class IncidenteControlador {

    @Autowired
    private IncidenteService service;

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Registra un nuevo incidente de mantenimiento")
    public ResponseEntity<Object> registrar(
            @Valid @RequestBody IncidenteDTO dto,
            BindingResult result) throws Excepcion {

        if (result.hasErrors()) {
            return ResponseEntity.badRequest()
                    .body(formatearErrores(result));
        }

        Incidente incidente = service.registrar(
                dto.getNumeroContrato(),
                dto.getTitulo(),
                dto.getDescripcion(),
                dto.getCategoria(),
                dto.getPrioridad()
        );

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(incidente.getId())
                .toUri();

        return ResponseEntity.created(location)
                .body(buildResponseBody(incidente));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consulta un incidente por su identificador")
    public ResponseEntity<IncidenteResponseDTO> getById(
            @PathVariable Long id) throws Excepcion {

        Incidente incidente = service.getById(id);

        return ResponseEntity.ok(buildResponseBody(incidente));
    }

    @GetMapping
    @Operation(summary = "Lista y filtra incidentes de mantenimiento")
    public ResponseEntity<List<IncidenteResponseDTO>> getIncidentes(
            @RequestParam(required = false) Long numeroContrato,
            @RequestParam(required = false) Incidente.Categoria categoria,
            @RequestParam(required = false) Incidente.Prioridad prioridad,
            @RequestParam(required = false) Incidente.Estado estado) {

        List<Incidente> incidentes = service.buscar(
                numeroContrato,
                categoria,
                prioridad,
                estado
        );

        List<IncidenteResponseDTO> dtos = new ArrayList<>();
        for (Incidente incidente : incidentes) {
            dtos.add(buildResponseBody(incidente));
        }

        return ResponseEntity.ok(dtos);
    }

    @PatchMapping(value = "/{id}/estado", consumes = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Cambia el estado de un incidente según las transiciones permitidas")
    public ResponseEntity<Object> cambiarEstado(
            @PathVariable Long id,
            @Valid @RequestBody CambioEstadoIncidenteDTO dto,
            BindingResult result) throws Excepcion {

        if (result.hasErrors()) {
            return ResponseEntity.badRequest()
                    .body(formatearErrores(result));
        }

        Incidente incidente = service.cambiarEstado(id, dto.getEstado());

        return ResponseEntity.ok(buildResponseBody(incidente));
    }

    @GetMapping("/{id}/historial")
    @Operation(summary = "Consulta el historial cronológico de estados de un incidente")
    public ResponseEntity<CollectionModel<HistorialEstadoIncidenteDTO>> getHistorial(
            @PathVariable Long id) throws Excepcion {

        List<HistorialEstadoIncidente> historial = service.getHistorial(id);

        List<HistorialEstadoIncidenteDTO> dtos = new ArrayList<>();
        for (HistorialEstadoIncidente item : historial) {
            dtos.add(new HistorialEstadoIncidenteDTO(item));
        }

        Link selfLink = WebMvcLinkBuilder.linkTo(IncidenteControlador.class)
                .slash(id)
                .slash("historial")
                .withSelfRel();

        Link incidenteLink = WebMvcLinkBuilder.linkTo(IncidenteControlador.class)
                .slash(id)
                .withRel("incidente");

        return ResponseEntity.ok(CollectionModel.of(dtos, selfLink, incidenteLink));
    }

    private IncidenteResponseDTO buildResponseBody(Incidente incidente) {

        IncidenteResponseDTO dto = new IncidenteResponseDTO(incidente);

        Link selfLink = WebMvcLinkBuilder.linkTo(IncidenteControlador.class)
                .slash(incidente.getId())
                .withSelfRel();
        dto.add(selfLink);

        Link contratoLink = WebMvcLinkBuilder.linkTo(ContratoRestController.class)
                .slash(incidente.getContrato().getNumero())
                .withRel("contrato");
        dto.add(contratoLink);

        Link historialLink = WebMvcLinkBuilder.linkTo(IncidenteControlador.class)
                .slash(incidente.getId())
                .slash("historial")
                .withRel("historial");
        dto.add(historialLink);

        Link informesLink = Link.of(
                ServletUriComponentsBuilder.fromCurrentContextPath()
                        .path("/informes-resolucion")
                        .queryParam("incidenteId", incidente.getId())
                        .toUriString(),
                "informes"
        );
        dto.add(informesLink);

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
