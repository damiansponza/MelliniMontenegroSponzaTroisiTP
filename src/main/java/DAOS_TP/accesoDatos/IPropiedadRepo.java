
package DAOS_TP.accesoDatos;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import DAOS_TP.entidades.Propiedad;

/**
 * @author Damian Sponza
 */
public interface IPropiedadRepo extends JpaRepository<Propiedad, Long> {

    @Override
    @EntityGraph(attributePaths = {"fotos", "ciudad", "propietario"})
    List<Propiedad> findAll();

    @Override
    @EntityGraph(attributePaths = {"fotos", "ciudad", "propietario"})
    Optional<Propiedad> findById(Long id);
}
