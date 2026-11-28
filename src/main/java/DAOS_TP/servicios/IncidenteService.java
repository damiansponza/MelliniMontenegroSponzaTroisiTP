package DAOS_TP.servicios;

import java.util.List;

import DAOS_TP.entidades.HistorialEstadoIncidente;
import DAOS_TP.entidades.Incidente;
import DAOS_TP.excepciones.Excepcion;

public interface IncidenteService {

    Incidente registrar(
            Long numeroContrato,
            String titulo,
            String descripcion,
            Incidente.Categoria categoria,
            Incidente.Prioridad prioridad
    ) throws Excepcion;

    Incidente getById(Long id) throws Excepcion;

    List<Incidente> buscar(
            Long numeroContrato,
            Incidente.Categoria categoria,
            Incidente.Prioridad prioridad,
            Incidente.Estado estado
    );

    Incidente cambiarEstado(Long id, Incidente.Estado nuevoEstado) throws Excepcion;

    List<HistorialEstadoIncidente> getHistorial(Long id) throws Excepcion;
}