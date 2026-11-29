package DAOS_TP.accesoDatos;

import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import DAOS_TP.entidades.InformeResolucion;

public interface IInformeResolucionRepo extends JpaRepository<InformeResolucion, Long> {

    @EntityGraph(attributePaths = "incidente")
    List<InformeResolucion> findAllByOrderByFechaResolucionAscIdAsc();

    @EntityGraph(attributePaths = "incidente")
    List<InformeResolucion> findByIncidente_IdOrderByFechaResolucionAscIdAsc(Long incidenteId);
}
