package DAOS_TP.accesoDatos;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import DAOS_TP.entidades.HistorialEstadoIncidente;

@Repository
public interface IHistorialEstadoIncidenteRepo extends JpaRepository<HistorialEstadoIncidente, Long> {

    List<HistorialEstadoIncidente> findByIncidenteIdOrderByFechaHoraAscIdAsc(Long incidenteId);
}