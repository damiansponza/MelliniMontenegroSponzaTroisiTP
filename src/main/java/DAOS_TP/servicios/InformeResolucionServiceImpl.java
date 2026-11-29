package DAOS_TP.servicios;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import DAOS_TP.accesoDatos.IIncidenteRepo;
import DAOS_TP.accesoDatos.IInformeResolucionRepo;
import DAOS_TP.entidades.Incidente;
import DAOS_TP.entidades.InformeResolucion;
import DAOS_TP.excepciones.Excepcion;
import DAOS_TP.presentacion.ciudades.informes.InformeResolucionDTO;

@Service
@Validated
@Transactional(readOnly = true)
public class InformeResolucionServiceImpl implements InformeResolucionService {

    private final IInformeResolucionRepo informeRepo;
    private final IIncidenteRepo incidenteRepo;

    public InformeResolucionServiceImpl(IInformeResolucionRepo informeRepo, IIncidenteRepo incidenteRepo) {
        this.informeRepo = informeRepo;
        this.incidenteRepo = incidenteRepo;
    }

    @Override
    @Transactional(rollbackFor = Excepcion.class)
    public InformeResolucion registrar(InformeResolucionDTO dto) throws Excepcion {
        Incidente incidente = incidenteRepo.findIncidenteById(dto.getIncidenteId())
                .orElseThrow(() -> new Excepcion("incidenteId", "No existe el incidente indicado.", 404));

        if (incidente.getEstado() != Incidente.Estado.EN_PROCESO) {
            throw new Excepcion("estado", "Solo se pueden resolver incidentes en estado EN_PROCESO.", 409);
        }

        LocalDateTime ahora = LocalDateTime.now().truncatedTo(ChronoUnit.MICROS);
        String observaciones = dto.getObservaciones();
        InformeResolucion informe = new InformeResolucion(
                incidente, dto.getTrabajoRealizado().strip(), ahora, dto.getCosto(),
                observaciones == null ? null : observaciones.strip(), dto.getResponsable().strip());

        incidente.registrarTransicion(Incidente.Estado.RESUELTO, ahora);
        return informeRepo.save(informe);
    }

    @Override
    public InformeResolucion getById(Long id) throws Excepcion {
        return informeRepo.findById(id)
                .orElseThrow(() -> new Excepcion("id", "No existe el informe de resolución indicado.", 404));
    }

    @Override
    public List<InformeResolucion> buscar(Long incidenteId) {
        if (incidenteId == null) {
            return informeRepo.findAllByOrderByFechaResolucionAscIdAsc();
        }
        return informeRepo.findByIncidente_IdOrderByFechaResolucionAscIdAsc(incidenteId);
    }
}
