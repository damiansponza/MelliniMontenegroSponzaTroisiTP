
package DAOS_TP.accesoDatos;

import DAOS_TP.entidades.Contrato;

import org.springframework.data.jpa.repository.JpaRepository;

public interface IContratoRepo extends JpaRepository<Contrato, Long> {

    boolean existsByInquilinoDniOrPropietarioDni(
            Long dniInquilino,
            Long dniPropietario);
}
