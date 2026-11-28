

package DAOS_TP.presentacion.ciudades.contratos;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import DAOS_TP.entidades.Contrato;

/**
 * @author Damian Sponza
 */
public class ContratoDTO {

    @NotNull
    @Positive
    private Long numero;

    @NotNull
    private LocalDate fecha;

    @NotNull
    @Positive
    private Long dniInquilino;

    @NotNull
    @Positive
    private Long dniPropietario;

    @NotNull
    @Positive
    private Long idPropiedad;

    @NotNull
    @Positive
    private Integer duracionMeses;

    @NotNull
    @DecimalMin("0.01")
    private BigDecimal importeMensual;

    @NotNull
    @Min(1)
    @Max(31)
    private Integer diaVencimiento;

    private String descripcion;

    public Long getNumero() {
        return numero;
    }

    public void setNumero(Long numero) {
        this.numero = numero;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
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

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public Contrato toPojo() {
        Contrato pojo = new Contrato();

        pojo.setNumero(numero);
        pojo.setFecha(java.sql.Date.valueOf(fecha));
        pojo.setDuracionMeses(duracionMeses);
        pojo.setImporteMensual(importeMensual);
        pojo.setDiaVencimiento(diaVencimiento);
        pojo.setDescripcion(descripcion);

        return pojo;
    }
}
