package DAOS_TP.presentacion.ciudades.incidentes;

import jakarta.validation.constraints.NotNull;

import DAOS_TP.entidades.Incidente;

public class CambioEstadoIncidenteDTO {

    @NotNull(message = "El nuevo estado es obligatorio.")
    private Incidente.Estado estado;

    public Incidente.Estado getEstado() {
        return estado;
    }

    public void setEstado(Incidente.Estado estado) {
        this.estado = estado;
    }
}