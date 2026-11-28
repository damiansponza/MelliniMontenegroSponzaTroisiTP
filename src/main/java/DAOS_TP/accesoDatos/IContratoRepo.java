package DAOS_TP.accesoDatos;

import DAOS_TP.entidades.Contrato;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * @author Damian Sponza
 */
public interface IContratoRepo extends JpaRepository<Contrato, Long> {

    boolean existsByInquilinoDniOrPropietarioDni(
            Long dniInquilino,
            Long dniPropietario);

    boolean existsByPropiedad_IdAndEstado(
            Long idPropiedad,
            Contrato.Estado estado);

    boolean existsByPropiedad_IdAndEstadoAndEliminadoFalse(
            Long idPropiedad,
            Contrato.Estado estado);
}