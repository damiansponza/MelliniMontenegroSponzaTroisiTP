package DAOS_TP.presentacion.ciudades.contratos;

import java.math.BigDecimal;
import java.util.Date;

import org.springframework.hateoas.RepresentationModel;
import org.springframework.hateoas.Links;

import io.swagger.v3.oas.annotations.media.Schema;
import DAOS_TP.entidades.Contrato;

/**
 * @author Damian Sponza
 */
public class ContratoResponseDTO extends RepresentationModel<ContratoResponseDTO> {

    private Long numero;
    private Date fecha;
    private Date fechaFin;

    private Long dniInquilino;
    private Long dniPropietario;
    private Long idPropiedad;

    private Integer duracionMeses;
    private BigDecimal importeMensual;
    private Integer diaVencimiento;

    private String estado;
    private boolean eliminado;

    public ContratoResponseDTO(Contrato pojo) {

        this.numero = pojo.getNumero();
        this.fecha = pojo.getFecha();

        this.fechaFin = pojo.getFechaFin();

        this.dniInquilino = pojo.getInquilino() != null
                ? pojo.getInquilino().getDni()
                : null;

        this.dniPropietario = pojo.getPropietario() != null
                ? pojo.getPropietario().getDni()
                : null;

        this.idPropiedad = pojo.getPropiedad() != null
                ? pojo.getPropiedad().getId()
                : null;

        this.duracionMeses = pojo.getDuracionMeses();
        this.importeMensual = pojo.getImporteMensual();
        this.diaVencimiento = pojo.getDiaVencimiento();

        this.estado = pojo.getEstado() != null
                ? pojo.getEstado().name()
                : null;

        this.eliminado = pojo.isEliminado();
    }

    public Long getNumero() {
        return numero;
    }

    public void setNumero(Long numero) {
        this.numero = numero;
    }

    public Date getFecha() {
        return fecha;
    }

    public void setFecha(Date fecha) {
        this.fecha = fecha;
    }

    public Date getFechaFin() {
        return fechaFin;
    }

    public void setFechaFin(Date fechaFin) {
        this.fechaFin = fechaFin;
    }

    public Long getDniInquilino() {
        return dniInquilino;
    }

    public void setDniInquilino(Long dniInquilino) {
        this.dniInquilino = dniInquilino;
    }

    public Long getDniPropietario() {
        return dniPropietario;
    }

    public void setDniPropietario(Long dniPropietario) {
        this.dniPropietario = dniPropietario;
    }

    public Long getIdPropiedad() {
        return idPropiedad;
    }

    public void setIdPropiedad(Long idPropiedad) {
        this.idPropiedad = idPropiedad;
    }

    public Integer getDuracionMeses() {
        return duracionMeses;
    }

    public void setDuracionMeses(Integer duracionMeses) {
        this.duracionMeses = duracionMeses;
    }

    public BigDecimal getImporteMensual() {
        return importeMensual;
    }

    public void setImporteMensual(BigDecimal importeMensual) {
        this.importeMensual = importeMensual;
    }

    public Integer getDiaVencimiento() {
        return diaVencimiento;
    }

    public void setDiaVencimiento(Integer diaVencimiento) {
        this.diaVencimiento = diaVencimiento;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public boolean isEliminado() {
        return eliminado;
    }

    public void setEliminado(boolean eliminado) {
        this.eliminado = eliminado;
    }

    // Oculta los links en los ejemplos de Swagger.
    @Schema(hidden = true)
    @Override
    public Links getLinks() {
        return super.getLinks();
    }
}