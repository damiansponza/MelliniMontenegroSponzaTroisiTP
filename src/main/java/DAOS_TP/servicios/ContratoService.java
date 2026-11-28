

package DAOS_TP.servicios;

import java.util.List;
import java.util.Optional;

import DAOS_TP.entidades.Contrato;
import DAOS_TP.excepciones.Excepcion;
import DAOS_TP.presentacion.ciudades.contratos.ContratoDTO;

/**
 * @author Damian Sponza
 */
public interface ContratoService {

    List<Contrato> getAll();

    Optional<Contrato> getById(Long numero) throws Excepcion;

    Long insert(ContratoDTO dto) throws Excepcion;

    Contrato update(ContratoDTO dto, Long numero) throws Excepcion;

    Contrato activar(Long numero) throws Excepcion;

    void delete(Long numero) throws Excepcion;
}
