package DAOS_TP.accesoDatos;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import DAOS_TP.entidades.Incidente;

@Repository
public interface IIncidenteRepo extends JpaRepository<Incidente, Long> {

    @Query("""
            SELECT i FROM Incidente i
            WHERE (:numeroContrato IS NULL OR i.contrato.numero = :numeroContrato)
              AND (:categoria IS NULL OR i.categoria = :categoria)
              AND (:prioridad IS NULL OR i.prioridad = :prioridad)
              AND (:estado IS NULL OR i.estado = :estado)
            ORDER BY i.fechaHoraAlta DESC, i.id DESC
            """)
    List<Incidente> buscarConFiltros(
            @Param("numeroContrato") Long numeroContrato,
            @Param("categoria") Incidente.Categoria categoria,
            @Param("prioridad") Incidente.Prioridad prioridad,
            @Param("estado") Incidente.Estado estado
    );
}