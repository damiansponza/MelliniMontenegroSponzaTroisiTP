
package DAOS_TP.accesoDatos;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import DAOS_TP.entidades.Factura;

public interface IFacturaRepo extends JpaRepository<Factura, Long> {

    boolean existsByContrato_NumeroAndPeriodoAndFacturacionMensualTrueAndEstadoNot(
            Long numeroContrato,
            String periodo,
            Factura.Estado estado
    );

    @Query("""
        SELECT f FROM Factura f
        WHERE (:numeroContrato IS NULL OR f.contrato.numero = :numeroContrato)
        AND (:periodo IS NULL OR f.periodo = :periodo)
        AND (:estado IS NULL OR f.estado = :estado)
        ORDER BY f.fechaEmision DESC
        """)
    List<Factura> buscar(
            @Param("numeroContrato") Long numeroContrato,
            @Param("periodo") String periodo,
            @Param("estado") Factura.Estado estado
    );
}
