
package DAOS_TP.servicios;

import java.util.List;
import java.util.Optional;

import DAOS_TP.entidades.Propiedad;
import DAOS_TP.excepciones.Excepcion;
import DAOS_TP.presentacion.ciudades.propiedades.PropiedadDTO;

/**
 * @author Damian Sponza
 */
public interface PropiedadService {

    List<Propiedad> getAll();

    Optional<Propiedad> getById(Long id) throws Excepcion;

    Long insert(PropiedadDTO dto) throws Excepcion;

    Propiedad cambiarEstado(
            Long id,
            Propiedad.EstadoDisponibilidad estado
    ) throws Excepcion;
}
