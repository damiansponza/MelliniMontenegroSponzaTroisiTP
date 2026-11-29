package DAOS_TP.presentacion.ciudades.publicaciones;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.springframework.hateoas.Links;
import org.springframework.hateoas.RepresentationModel;

import io.swagger.v3.oas.annotations.media.Schema;

import DAOS_TP.entidades.Publicacion;

public class PublicacionResponseDTO extends RepresentationModel<PublicacionResponseDTO> {

    private final Long id;
    private final Long idPropiedad;
    private final BigDecimal precioMensual;
    private final String condiciones;
    private final LocalDate fechaPublicacion;
    private final Publicacion.Estado estado;

    public PublicacionResponseDTO(Publicacion publicacion) {
        this.id = publicacion.getId();
        this.idPropiedad = publicacion.getPropiedad().getId();
        this.precioMensual = publicacion.getPrecioMensual();
        this.condiciones = publicacion.getCondiciones();
        this.fechaPublicacion = publicacion.getFechaPublicacion();
        this.estado = publicacion.getEstado();
    }

    public Long getId() {
        return id;
    }

    public Long getIdPropiedad() {
        return idPropiedad;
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

    public Publicacion.Estado getEstado() {
        return estado;
    }

    @Schema(hidden = true)
    @Override
    public Links getLinks() {
        return super.getLinks();
    }
}
