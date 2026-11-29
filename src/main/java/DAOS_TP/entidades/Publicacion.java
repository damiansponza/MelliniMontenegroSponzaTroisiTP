package DAOS_TP.entidades;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

@Entity
public class Publicacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "propiedad_id", nullable = false)
    private Propiedad propiedad;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal precioMensual;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String condiciones;

    @Column(nullable = false)
    private LocalDate fechaPublicacion;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Estado estado;

    public enum Estado {
        ACTIVA,
        PAUSADA,
        FINALIZADA
    }

    protected Publicacion() {
    }

    public Publicacion(Propiedad propiedad, BigDecimal precioMensual, String condiciones,
                       LocalDate fechaPublicacion) {
        this.propiedad = propiedad;
        this.precioMensual = precioMensual;
        this.condiciones = condiciones;
        this.fechaPublicacion = fechaPublicacion;
        this.estado = Estado.ACTIVA;
    }

    public Long getId() {
        return id;
    }

    public Propiedad getPropiedad() {
        return propiedad;
    }

    public BigDecimal getPrecioMensual() {
        return precioMensual;
    }

    public String getCondiciones() {
        return condiciones;
    }

    public LocalDate getFechaPublicacion() {
        return fechaPublicacion;
    }

    public Estado getEstado() {
        return estado;
    }

    public void setEstado(Estado estado) {
        this.estado = estado;
    }
}
