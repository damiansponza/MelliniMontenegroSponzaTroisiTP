package DAOS_TP.presentacion.ciudades.informes;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.springframework.hateoas.Links;
import org.springframework.hateoas.RepresentationModel;

import io.swagger.v3.oas.annotations.media.Schema;

import DAOS_TP.entidades.InformeResolucion;

public class InformeResolucionResponseDTO extends RepresentationModel<InformeResolucionResponseDTO> {

    private final Long id;
    private final Long incidenteId;
    private final String trabajoRealizado;
    private final LocalDateTime fechaResolucion;
    private final BigDecimal costo;
    private final String observaciones;
    private final String responsable;

    public InformeResolucionResponseDTO(InformeResolucion informe) {
        id = informe.getId();
        incidenteId = informe.getIncidente().getId();
        trabajoRealizado = informe.getTrabajoRealizado();
        fechaResolucion = informe.getFechaResolucion();
        costo = informe.getCosto();
        observaciones = informe.getObservaciones();
        responsable = informe.getResponsable();
    }

    public Long getId() {
        return id;
    }

    public Long getIncidenteId() {
        return incidenteId;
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

    @Schema(hidden = true)
    @Override
    public Links getLinks() {
        return super.getLinks();
    }
}
