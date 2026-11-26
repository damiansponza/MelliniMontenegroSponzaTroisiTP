
package DAOS_TP.presentacion.ciudades.facturas;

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

import DAOS_TP.entidades.Factura;
import DAOS_TP.error.ErrorAtributo;
import DAOS_TP.excepciones.Excepcion;
import DAOS_TP.presentacion.ciudades.contratos.ContratoRestController;
import DAOS_TP.presentacion.ciudades.pagos.PagoControlador;
import DAOS_TP.servicios.FacturaService;
import DAOS_TP.servicios.PagoService;

/**
 * @author Damian Sponza
 */
@RestController
@RequestMapping(value = "/facturas", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Facturas", description = "Operaciones sobre facturas de alquiler")
public class FacturaControlador {

    @Autowired
    private FacturaService service;

    @Autowired
    private PagoService pagoService;

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Emite una factura de alquiler")
    public ResponseEntity<Object> emitir(
            @Valid @RequestBody FacturaDTO dto,
            BindingResult result) throws Excepcion {

        if (result.hasErrors()) {
            return ResponseEntity.badRequest()
                    .body(formatearErrores(result));
        }

        Factura factura = service.emitir(
                dto.getNumeroContrato(),
                dto.getPeriodo(),
                dto.getConcepto(),
                dto.getFechaEmision(),
                dto.getFechaVencimiento(),
                dto.getImporte()
        );

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(factura.getId())
                .toUri();

        return ResponseEntity.created(location)
                .body(buildResponseBody(factura));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consulta una factura por su identificador")
    public ResponseEntity<FacturaResponseDTO> getById(
            @PathVariable Long id) throws Excepcion {

        Factura factura = service.getById(id);

        return ResponseEntity.ok(buildResponseBody(factura));
    }

    @GetMapping
    @Operation(summary = "Lista y filtra facturas")
    public ResponseEntity<List<FacturaResponseDTO>> getFacturas(
            @RequestParam(required = false) Long numeroContrato,
            @RequestParam(required = false) String periodo,
            @RequestParam(required = false) Factura.Estado estado)
            throws Excepcion {

        List<Factura> facturas = service.buscar(
                numeroContrato,
                periodo,
                estado
        );

        List<FacturaResponseDTO> dtos = new ArrayList<>();

        for (Factura factura : facturas) {
            dtos.add(buildResponseBody(factura));
        }

        return ResponseEntity.ok(dtos);
    }

    @PatchMapping("/{id}/estado")
    @Operation(summary = "Anula una factura pendiente o vencida")
    public ResponseEntity<FacturaResponseDTO> anular(
            @PathVariable Long id) throws Excepcion {

        Factura factura = service.anular(id);

        return ResponseEntity.ok(buildResponseBody(factura));
    }

    private FacturaResponseDTO buildResponseBody(Factura factura) {

        FacturaResponseDTO dto = new FacturaResponseDTO(factura);

        Link selfLink = WebMvcLinkBuilder.linkTo(FacturaControlador.class)
                .slash(factura.getId())
                .withSelfRel();

        dto.add(selfLink);

        Link contratoLink = WebMvcLinkBuilder
                .linkTo(ContratoRestController.class)
                .slash(factura.getContrato().getNumero())
                .withRel("contrato");

        dto.add(contratoLink);

        pagoService.buscarPorFacturaId(factura.getId()).ifPresent(pago -> {
            Link pagoLink = WebMvcLinkBuilder
                    .linkTo(PagoControlador.class)
                    .slash(pago.getId())
                    .withRel("pago");
            dto.add(pagoLink);
        });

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
