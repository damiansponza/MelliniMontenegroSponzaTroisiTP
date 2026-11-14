
package DAOS_TP.presentacion.ciudades.facturas;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.springframework.hateoas.Links;
import org.springframework.hateoas.RepresentationModel;

import io.swagger.v3.oas.annotations.media.Schema;

import DAOS_TP.entidades.Factura;

/**
 * @author Damian Sponza
 */
public class FacturaResponseDTO extends RepresentationModel<FacturaResponseDTO> {

    private Long id;

    private Long numeroContrato;

    private String periodo;

    private String concepto;

    private LocalDate fechaEmision;

    private LocalDate fechaVencimiento;

    private BigDecimal importe;

    private Factura.Estado estado;

    private boolean facturacionMensual;

    public FacturaResponseDTO(Factura pojo) {

        super();

        this.id = pojo.getId();
        this.numeroContrato = pojo.getContrato().getNumero();
        this.periodo = pojo.getPeriodo();
        this.concepto = pojo.getConcepto();
        this.fechaEmision = pojo.getFechaEmision();
        this.fechaVencimiento = pojo.getFechaVencimiento();
        this.importe = pojo.getImporte();
        this.estado = pojo.getEstado();
        this.facturacionMensual = pojo.isFacturacionMensual();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getNumeroContrato() {
        return numeroContrato;
    }

    public void setNumeroContrato(Long numeroContrato) {
        this.numeroContrato = numeroContrato;
    }

    public String getPeriodo() {
        return periodo;
    }

    public void setPeriodo(String periodo) {
        this.periodo = periodo;
    }

    public String getConcepto() {
        return concepto;
    }

    public void setConcepto(String concepto) {
        this.concepto = concepto;
    }

    public LocalDate getFechaEmision() {
        return fechaEmision;
    }

    public void setFechaEmision(LocalDate fechaEmision) {
        this.fechaEmision = fechaEmision;
    }

    public LocalDate getFechaVencimiento() {
        return fechaVencimiento;
    }

    public void setFechaVencimiento(LocalDate fechaVencimiento) {
        this.fechaVencimiento = fechaVencimiento;
    }

    public BigDecimal getImporte() {
        return importe;
    }

    public void setImporte(BigDecimal importe) {
        this.importe = importe;
    }

    public Factura.Estado getEstado() {
        return estado;
    }

    public void setEstado(Factura.Estado estado) {
        this.estado = estado;
    }

    public boolean isFacturacionMensual() {
        return facturacionMensual;
    }

    public void setFacturacionMensual(boolean facturacionMensual) {
        this.facturacionMensual = facturacionMensual;
    }

    @Schema(hidden = true)
    @Override
    public Links getLinks() {
        return super.getLinks();
    }
}

