package DAOS_TP.presentacion.ciudades.pagos;

import java.net.URI;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.hateoas.Link;
import org.springframework.hateoas.server.mvc.WebMvcLinkBuilder;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;

import DAOS_TP.entidades.Pago;
import DAOS_TP.error.ErrorAtributo;
import DAOS_TP.excepciones.Excepcion;
import DAOS_TP.presentacion.ciudades.facturas.FacturaControlador;
import DAOS_TP.servicios.PagoService;

/**
 * @author Elián Montenegro
 */
@RestController
@RequestMapping(value = "/pagos", produces = MediaType.APPLICATION_JSON_VALUE)
@Validated
@Tag(name = "Pagos", description = "Operaciones para registrar y consultar pagos de facturas de alquiler")
public class PagoControlador {

    @Autowired
    private PagoService service;

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Registra el pago total de una factura pendiente o vencida")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Pago registrado correctamente y factura actualizada a PAGADA"),
        @ApiResponse(responseCode = "400", description = "Datos faltantes, formatos inválidos o importe/fecha fuera de regla"),
        @ApiResponse(responseCode = "404", description = "Factura asociada inexistente"),
        @ApiResponse(responseCode = "409", description = "Conflicto de negocio: factura anulada o ya pagada")
    })
    public ResponseEntity<Object> registrar(
            @Valid @RequestBody PagoDTO dto,
            BindingResult result) throws Excepcion {

        if (result.hasErrors()) {
            return ResponseEntity.badRequest()
                    .body(formatearErrores(result));
        }

        Pago pago = service.registrar(
                dto.getFacturaId(),
                dto.getFechaPago(),
                dto.getMedioPago(),
                dto.getImportePagado(),
                dto.getInteres()
        );

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(pago.getId())
                .toUri();

        return ResponseEntity.created(location)
                .body(buildResponseBody(pago));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consulta un pago por su identificador")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Pago encontrado"),
        @ApiResponse(responseCode = "400", description = "Identificador inválido"),
        @ApiResponse(responseCode = "404", description = "Pago inexistente")
    })
    public ResponseEntity<PagoResponseDTO> getById(
            @PathVariable @Min(value = 1, message = "El identificador debe ser mayor o igual a 1.") Long id)
            throws Excepcion {

        Pago pago = service.getById(id);

        return ResponseEntity.ok(buildResponseBody(pago));
    }

    @GetMapping
    @Operation(summary = "Lista y filtra pagos registrados")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Listado de pagos obtenido correctamente"),
        @ApiResponse(responseCode = "400", description = "Parámetros de filtrado inválidos")
    })
    public ResponseEntity<List<PagoResponseDTO>> getPagos(
            @RequestParam(required = false) Long facturaId,
            @RequestParam(required = false) Pago.MedioPago medioPago,
            @RequestParam(required = false) LocalDate fechaDesde,
            @RequestParam(required = false) LocalDate fechaHasta)
            throws Excepcion {

        List<Pago> pagos = service.buscar(
                facturaId,
                medioPago,
                fechaDesde,
                fechaHasta
        );

        List<PagoResponseDTO> dtos = new ArrayList<>();

        for (Pago pago : pagos) {
            dtos.add(buildResponseBody(pago));
        }

        return ResponseEntity.ok(dtos);
    }

    private PagoResponseDTO buildResponseBody(Pago pago) {

        PagoResponseDTO dto = new PagoResponseDTO(pago);

        Link selfLink = WebMvcLinkBuilder.linkTo(PagoControlador.class)
                .slash(pago.getId())
                .withSelfRel();

        dto.add(selfLink);

        Link facturaLink = WebMvcLinkBuilder
                .linkTo(FacturaControlador.class)
                .slash(pago.getFactura().getId())
                .withRel("factura");

        dto.add(facturaLink);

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
