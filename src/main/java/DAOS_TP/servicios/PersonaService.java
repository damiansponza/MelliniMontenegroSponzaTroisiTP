
package DAOS_TP.servicios;

import java.util.List;
import java.util.Optional;

import DAOS_TP.entidades.Persona;
import DAOS_TP.excepciones.Excepcion;
import DAOS_TP.presentacion.ciudades.personas.PersonaDTO;

public interface PersonaService {

    List<Persona> getAll();

    Optional<Persona> getById(Long dni) throws Excepcion;

    Long insert(PersonaDTO dto) throws Excepcion;

    Persona update(PersonaDTO dto, Long dni) throws Excepcion;

    void delete(Long dni) throws Excepcion;
}
