package DAOS_TP.presentacion.ciudades.incidentes;

import java.time.LocalDateTime;

import DAOS_TP.entidades.HistorialEstadoIncidente;
import DAOS_TP.entidades.Incidente;

public class HistorialEstadoIncidenteDTO {

    private Long id;
    private Incidente.Estado estadoAnterior;
    private Incidente.Estado estadoNuevo;
    private LocalDateTime fechaHora;

    public HistorialEstadoIncidenteDTO(HistorialEstadoIncidente pojo) {
        this.id = pojo.getId();
        this.estadoAnterior = pojo.getEstadoAnterior();
        this.estadoNuevo = pojo.getEstadoNuevo();
        this.fechaHora = pojo.getFechaHora();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Incidente.Estado getEstadoAnterior() {
        return estadoAnterior;
    }

    public void setEstadoAnterior(Incidente.Estado estadoAnterior) {
        this.estadoAnterior = estadoAnterior;
    }

    public Incidente.Estado getEstadoNuevo() {
        return estadoNuevo;
    }

    public void setEstadoNuevo(Incidente.Estado estadoNuevo) {
        this.estadoNuevo = estadoNuevo;
    }

    public LocalDateTime getFechaHora() {
        return fechaHora;
    }

    public void setFechaHora(LocalDateTime fechaHora) {
        this.fechaHora = fechaHora;
    }
}
