
package DAOS_TP.accesoDatos;

import java.util.List;

import DAOS_TP.entidades.Ciudad;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ICiudadRepo extends JpaRepository<Ciudad, Long> {

    @Query("SELECT c FROM Ciudad c WHERE c.nombre like :nombre or c.provincia.id = :idProvinciaSeleccionada")
    List<Ciudad> findByNombreOrIdProvincia(
            @Param("nombre") String nombre,
            @Param("idProvinciaSeleccionada") Long idProvinciaSeleccionada);

    @Query("SELECT c FROM Ciudad c WHERE c.nombre like :nombre and c.provincia.id = :idProvinciaSeleccionada")
    List<Ciudad> findByNombreAndIdProvincia(
            @Param("nombre") String nombre,
            @Param("idProvinciaSeleccionada") Long idProvinciaSeleccionada);

    /**
     * Busca las ciudades que coincidan con el nombre indicado,
     * pertenezcan a la provincia indicada y tengan un ID distinto.
     */
    @Query("SELECT c FROM Ciudad c WHERE c.nombre like :nombre and c.provincia.id = :idProvinciaSeleccionada and c.id <> :idDistintoDe")
    List<Ciudad> findByNombreAndIdProvinciaAndIdNot(
            @Param("nombre") String nombre,
            @Param("idProvinciaSeleccionada") Long idProvinciaSeleccionada,
            @Param("idDistintoDe") Long idDistintoDe);
}
