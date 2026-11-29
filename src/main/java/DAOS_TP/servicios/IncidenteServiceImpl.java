package DAOS_TP.servicios;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import DAOS_TP.accesoDatos.IContratoRepo;
import DAOS_TP.accesoDatos.IHistorialEstadoIncidenteRepo;
import DAOS_TP.accesoDatos.IIncidenteRepo;
import DAOS_TP.entidades.Contrato;
import DAOS_TP.entidades.HistorialEstadoIncidente;
import DAOS_TP.entidades.Incidente;
import DAOS_TP.excepciones.Excepcion;

@Service
public class IncidenteServiceImpl implements IncidenteService {

    @Autowired
    private IIncidenteRepo incidenteRepo;

    @Autowired
    private IHistorialEstadoIncidenteRepo historialRepo;

    @Autowired
    private IContratoRepo contratoRepo;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Incidente registrar(
            Long numeroContrato,
            String titulo,
            String descripcion,
            Incidente.Categoria categoria,
            Incidente.Prioridad prioridad) throws Excepcion {

        Contrato contrato = contratoRepo.findById(numeroContrato)
                .orElseThrow(() -> new Excepcion(
                        "numeroContrato",
                        "No existe un contrato con el número " + numeroContrato,
                        404
                ));

        if (contrato.isEliminado() || contrato.getEstado() != Contrato.Estado.ACTIVO) {
            throw new Excepcion(
                    "numeroContrato",
                    "El contrato debe encontrarse activo y no eliminado para registrar un incidente.",
                    409
            );
        }

        LocalDateTime ahora = LocalDateTime.now();
        LocalDate hoy = ahora.toLocalDate();

        LocalDate inicio = convertirALocalDate(contrato.getFechaInicio());
        LocalDate fin = convertirALocalDate(contrato.getFechaFin());

        if (inicio == null || fin == null || hoy.isBefore(inicio) || hoy.isAfter(fin)) {
            throw new Excepcion(
                    "numeroContrato",
                    "El contrato no se encuentra vigente en la fecha actual.",
                    409
            );
        }

        Incidente incidente = new Incidente();
        incidente.setContrato(contrato);
        incidente.setTitulo(titulo.trim());
        incidente.setDescripcion(descripcion.trim());
        incidente.setCategoria(categoria);
        incidente.setPrioridad(prioridad);
        incidente.setFechaHoraAlta(ahora);
        incidente.setEstado(Incidente.Estado.ABIERTO);

        Incidente guardado = incidenteRepo.save(incidente);

        HistorialEstadoIncidente entradaInicial = new HistorialEstadoIncidente();
        entradaInicial.setIncidente(guardado);
        entradaInicial.setEstadoAnterior(null);
        entradaInicial.setEstadoNuevo(Incidente.Estado.ABIERTO);
        entradaInicial.setFechaHora(ahora);
        historialRepo.save(entradaInicial);

        guardado.getHistorial().add(entradaInicial);

        return guardado;
    }

    @Override
    @Transactional(readOnly = true)
    public Incidente getById(Long id) throws Excepcion {
        return incidenteRepo.findById(id)
                .orElseThrow(() -> new Excepcion(
                        "id",
                        "No existe un incidente con el identificador " + id,
                        404
                ));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Incidente> buscar(
            Long numeroContrato,
            Incidente.Categoria categoria,
            Incidente.Prioridad prioridad,
            Incidente.Estado estado) {

        return incidenteRepo.buscarConFiltros(numeroContrato, categoria, prioridad, estado);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Incidente cambiarEstado(Long id, Incidente.Estado nuevoEstado) throws Excepcion {

        Incidente incidente = getById(id);
        Incidente.Estado estadoActual = incidente.getEstado();

        if (nuevoEstado == Incidente.Estado.RESUELTO) {
            throw new Excepcion(
                    "estado",
                    "La resolución de un incidente debe realizarse exclusivamente mediante el servicio de informes de resolución (POST /informes-resolucion).",
                    409
            );
        }

        if (estadoActual == Incidente.Estado.CANCELADO) {
            throw new Excepcion(
                    "estado",
                    "Un incidente cancelado no admite nuevas transiciones de estado.",
                    409
            );
        }

        boolean transicionValida = switch (estadoActual) {
            case ABIERTO -> (nuevoEstado == Incidente.Estado.EN_PROCESO || nuevoEstado == Incidente.Estado.CANCELADO);
            case EN_PROCESO -> (nuevoEstado == Incidente.Estado.CANCELADO);
            case RESUELTO -> (nuevoEstado == Incidente.Estado.REABIERTO);
            case REABIERTO -> (nuevoEstado == Incidente.Estado.EN_PROCESO);
            case CANCELADO -> false;
        };

        if (!transicionValida) {
            throw new Excepcion(
                    "estado",
                    "No se permite cambiar el estado de " + estadoActual + " a " + nuevoEstado + ".",
                    409
            );
        }

        LocalDateTime ahora = LocalDateTime.now();

        incidente.setEstado(nuevoEstado);
        Incidente actualizado = incidenteRepo.save(incidente);

        HistorialEstadoIncidente registro = new HistorialEstadoIncidente();
        registro.setIncidente(actualizado);
        registro.setEstadoAnterior(estadoActual);
        registro.setEstadoNuevo(nuevoEstado);
        registro.setFechaHora(ahora);
        historialRepo.save(registro);

        return actualizado;
    }

    @Override
    @Transactional(readOnly = true)
    public List<HistorialEstadoIncidente> getHistorial(Long id) throws Excepcion {
        getById(id);
        return historialRepo.findByIncidenteIdOrderByFechaHoraAscIdAsc(id);
    }

    private LocalDate convertirALocalDate(Date fecha) {
        if (fecha == null) {
            return null;
        }
        if (fecha instanceof java.sql.Date sqlDate) {
            return sqlDate.toLocalDate();
        }
        return fecha.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }
}