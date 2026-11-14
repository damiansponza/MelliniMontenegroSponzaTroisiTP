
package DAOS_TP.accesoDatos;

import java.util.List;

import DAOS_TP.entidades.Provincia;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface IProvinciaRepo extends JpaRepository<Provincia, Long> {

    /**
     * Busca las provincias que coincidan con el nombre indicado.
     */
    List<Provincia> findByNombre(String nombre);

    /**
     * Busca las provincias que coincidan con el nombre indicado
     * y tengan un ID distinto al indicado.
     */
    List<Provincia> findByNombreAndIdNot(String nombre, Long idDistintoDe);

}
