
package DAOS_TP.presentacion.ciudades.provincias;

import org.springframework.hateoas.Links;
import org.springframework.hateoas.RepresentationModel;

import io.swagger.v3.oas.annotations.media.Schema;
import DAOS_TP.entidades.Provincia;

public class ProvinciaResponseDTO extends RepresentationModel<ProvinciaResponseDTO> {

    private Long id;
    private String nombre;

    public ProvinciaResponseDTO(Provincia pojo) {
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

    // Oculta los links en los ejemplos de respuestas de Swagger.
    // Los links siguen devolviéndose cuando se ejecuta el servicio.
    @Schema(hidden = true)
    @Override
    public Links getLinks() {
        return super.getLinks();
    }
}
