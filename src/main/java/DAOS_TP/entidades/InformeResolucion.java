package DAOS_TP.entidades;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "informes_resolucion")
public class InformeResolucion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "incidente_id", nullable = false)
    private Incidente incidente;

    @Column(nullable = false, length = 1000)
    private String trabajoRealizado;

    @Column(nullable = false)
    private LocalDateTime fechaResolucion;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal costo;

    @Column(length = 1000)
    private String observaciones;

    @Column(nullable = false)
    private String responsable;

    protected InformeResolucion() {
    }

    public InformeResolucion(Incidente incidente, String trabajoRealizado, LocalDateTime fechaResolucion,
                             BigDecimal costo, String observaciones, String responsable) {
        this.incidente = incidente;
        this.trabajoRealizado = trabajoRealizado;
        this.fechaResolucion = fechaResolucion;
        this.costo = costo;
        this.observaciones = observaciones;
        this.responsable = responsable;
    }

    public Long getId() {
        return id;
    }

    public Incidente getIncidente() {
        return incidente;
    }

    public String getTrabajoRealizado() {
        return trabajoRealizado;
    }

    public LocalDateTime getFechaResolucion() {
        return fechaResolucion;
    }

    public BigDecimal getCosto() {
        return costo;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public String getResponsable() {
        return responsable;
    }
}
