package DAOS_TP.servicios;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import DAOS_TP.entidades.InformeResolucion;
import DAOS_TP.excepciones.Excepcion;
import DAOS_TP.presentacion.ciudades.informes.InformeResolucionDTO;

public interface InformeResolucionService {

    InformeResolucion registrar(@NotNull @Valid InformeResolucionDTO dto) throws Excepcion;

    InformeResolucion getById(Long id) throws Excepcion;

    List<InformeResolucion> buscar(Long incidenteId);
}
