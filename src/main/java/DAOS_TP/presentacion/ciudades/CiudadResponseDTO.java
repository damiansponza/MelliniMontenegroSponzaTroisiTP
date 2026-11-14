
package DAOS_TP.presentacion.ciudades;

import org.springframework.hateoas.Links;
import org.springframework.hateoas.RepresentationModel;

import DAOS_TP.entidades.Ciudad;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Objeto utilizado para construir la respuesta de los servicios.
 * Incluye datos básicos y links HATEOAS para ampliar información.
 */
public class CiudadResponseDTO extends RepresentationModel<CiudadResponseDTO> {

    private Long id;
    private String nombre;

    /**
     * Construye el DTO correspondiente a partir del pojo pasado como argumento.
     */
    public CiudadResponseDTO(Ciudad pojo) {
        super();
        this.nombre = pojo.getNombre();
        this.id = pojo.getId();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    @Override
    public String toString() {
        return id + " - " + nombre;
    }

    // Oculta los links en los ejemplos de respuestas de Swagger.
    @Schema(hidden = true)
    @Override
    public Links getLinks() {
        return super.getLinks();
    }
}

