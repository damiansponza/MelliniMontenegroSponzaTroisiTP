
package DAOS_TP.servicios;

import java.util.List;
import java.util.Optional;

import DAOS_TP.entidades.Ciudad;
import DAOS_TP.excepciones.Excepcion;
import DAOS_TP.presentacion.ciudades.CiudadDTO;

/**
 * Clase que permite gestionar la entidad Ciudad en el sistema.
 * @author kuttel
 * @version 1.0
 */
public interface CiudadService {

    /**
     * Obtiene la lista completa de ciudades.
     * @return Todas las ciudades.
     */
    List<Ciudad> getAll();

    /**
     * Obtiene una ciudad determinada.
     * @param idCiudad Identificador de la ciudad buscada.
     * @return Ciudad encontrada.
     */
    Optional<Ciudad> getById(Long idCiudad) throws Excepcion;

    /**
     * Guarda una ciudad.
     * @param c Ciudad que se desea guardar.
     */
    void save(Ciudad c) throws Excepcion;

    /**
     * Elimina una ciudad del sistema.
     * @param id Identificador de la ciudad a eliminar.
     */
    void delete(Long id);

    /**
     * Crea una nueva ciudad.
     * @param dto Datos de la ciudad.
     * @return Identificador de la ciudad creada.
     */
    Long insert(CiudadDTO dto) throws Exception;

    /**
     * Actualiza los datos de una ciudad.
     * @param c Datos actualizados de la ciudad.
     * @param id Identificador de la ciudad.
     * @return Ciudad actualizada.
     */
    Ciudad update(CiudadDTO c, Long id) throws Exception;

}

