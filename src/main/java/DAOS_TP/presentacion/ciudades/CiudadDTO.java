
package DAOS_TP.presentacion.ciudades;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import DAOS_TP.entidades.Ciudad;

/**
 * Objeto necesario para insertar o eliminar una ciudad.
 * En lugar de referenciar al objeto Ciudad, utiliza el idCiudad,
 * lo cual resulta más sencillo de representar en JSON.
 */
public class CiudadDTO {

    @NotNull
    @Size(min = 2, max = 30, message = "El nombre debe tener entre 2 y 30 caracteres")
    private String nombre;

    @NotNull
    private Long idProvincia;

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public Long getIdProvincia() {
        return idProvincia;
    }

    public void setIdProvincia(Long idProvincia) {
        this.idProvincia = idProvincia;
    }

    public Ciudad toPojo() {
        Ciudad p = new Ciudad();
        p.setNombre(this.getNombre());
        return p;
    }
}

