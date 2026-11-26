package DAOS_TP.presentacion.ciudades.pagos;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.springframework.hateoas.Links;
import org.springframework.hateoas.RepresentationModel;

import io.swagger.v3.oas.annotations.media.Schema;

import DAOS_TP.entidades.Pago;

/**
 * @author Elián Montenegro
 */
public class PagoResponseDTO extends RepresentationModel<PagoResponseDTO> {

    private Long id;

    private Long facturaId;

    private LocalDate fechaPago;

    private Pago.MedioPago medioPago;

    private BigDecimal importePagado;

    private BigDecimal interes;

    public PagoResponseDTO(Pago pojo) {
        super();
        this.id = pojo.getId();
        this.facturaId = pojo.getFactura().getId();
        this.fechaPago = pojo.getFechaPago();
        this.medioPago = pojo.getMedioPago();
        this.importePagado = pojo.getImportePagado();
        this.interes = pojo.getInteres();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getFacturaId() {
        return facturaId;
    }

    public void setFacturaId(Long facturaId) {
        this.facturaId = facturaId;
    }

    public LocalDate getFechaPago() {
        return fechaPago;
    }

    public void setFechaPago(LocalDate fechaPago) {
        this.fechaPago = fechaPago;
    }

    public Pago.MedioPago getMedioPago() {
        return medioPago;
    }

    public void setMedioPago(Pago.MedioPago medioPago) {
        this.medioPago = medioPago;
    }

    public BigDecimal getImportePagado() {
        return importePagado;
    }

    public void setImportePagado(BigDecimal importePagado) {
        this.importePagado = importePagado;
    }

    public BigDecimal getInteres() {
        return interes;
    }

    public void setInteres(BigDecimal interes) {
        this.interes = interes;
    }

    @Schema(hidden = true)
    @Override
    public Links getLinks() {
        return super.getLinks();
    }
}
