
package DAOS_TP.accesoDatos;

import DAOS_TP.entidades.Persona;

import org.springframework.data.jpa.repository.JpaRepository;

public interface IPersonaRepo extends JpaRepository<Persona, Long> {

}
