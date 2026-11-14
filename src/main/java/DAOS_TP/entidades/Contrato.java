
package DAOS_TP.entidades;

import java.math.BigDecimal;
import jakarta.persistence.JoinColumn;
import java.util.Calendar;
import java.util.Date;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import jakarta.persistence.Transient;

/**
 * @author Damian Sponza
 */
@Entity
public class Contrato {

    @Id
    private Long numero;

    @Temporal(TemporalType.DATE)
    private Date fechaInicio;

    private Integer duracionMeses;
    
    @ManyToOne
    @JoinColumn(name = "propiedad_id")
    private Propiedad propiedad;
  
    @ManyToOne
    private Persona inquilino;

    @ManyToOne
    private Persona propietario;

    @Column(precision = 12, scale = 2)
    private BigDecimal importeMensual;

    private Integer diaVencimiento;

    private String descripcion;

    @Enumerated(EnumType.STRING)
    private Estado estado = Estado.BORRADOR;

    private boolean eliminado = false;

    public enum Estado {
        BORRADOR,
        ACTIVO,
        FINALIZADO,
        RESCINDIDO
    }

    public Long getNumero() {
        return numero;
    }

    public void setNumero(Long numero) {
        this.numero = numero;
    }

    public Date getFechaInicio() {
        return fechaInicio;
    }

    public void setFechaInicio(Date fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    public Date getFecha() {
        return fechaInicio;
    }

    public void setFecha(Date fecha) {
        this.fechaInicio = fecha;
    }

    @Transient
    public Date getFechaFin() {

        if (fechaInicio == null || duracionMeses == null || duracionMeses <= 0) {
            return null;
        }

        Calendar calendario = Calendar.getInstance();
        calendario.setTime(fechaInicio);

        int diaInicio = calendario.get(Calendar.DAY_OF_MONTH);

        calendario.set(Calendar.DAY_OF_MONTH, 1);
        calendario.add(Calendar.MONTH, duracionMeses);

        int ultimoDia = calendario.getActualMaximum(Calendar.DAY_OF_MONTH);

        calendario.set(Calendar.DAY_OF_MONTH, Math.min(diaInicio, ultimoDia));
        calendario.add(Calendar.DAY_OF_MONTH, -1);

        return calendario.getTime();
    }

    public Integer getDuracionMeses() {
        return duracionMeses;
    }

    public void setDuracionMeses(Integer duracionMeses) {
        this.duracionMeses = duracionMeses;
    }

    public Persona getInquilino() {
        return inquilino;
    }

    public void setInquilino(Persona inquilino) {
        this.inquilino = inquilino;
    }

    public Persona getPropietario() {
        return propietario;
    }

    public void setPropietario(Persona propietario) {
        this.propietario = propietario;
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

    public Estado getEstado() {
        return estado;
    }

    public void setEstado(Estado estado) {
        this.estado = estado;
    }

    public boolean isEliminado() {
        return eliminado;
    }

    public void setEliminado(boolean eliminado) {
        this.eliminado = eliminado;
    }
    public Propiedad getPropiedad() {
        return propiedad;
    }

    public void setPropiedad(Propiedad propiedad) {
        this.propiedad = propiedad;
    }
}
