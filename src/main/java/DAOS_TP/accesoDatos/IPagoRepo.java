package DAOS_TP.accesoDatos;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import DAOS_TP.entidades.Pago;

/**
 * @author Elián Montenegro
 */
public interface IPagoRepo extends JpaRepository<Pago, Long> {

    boolean existsByFactura_Id(Long facturaId);

    @Query("""
        SELECT p FROM Pago p
        JOIN FETCH p.factura f
        WHERE f.id = :facturaId
        """)
    Optional<Pago> findByFactura_Id(@Param("facturaId") Long facturaId);

    @Query("""
        SELECT p FROM Pago p
        JOIN FETCH p.factura f
        WHERE p.id = :id
        """)
    Optional<Pago> buscarPorIdConFactura(@Param("id") Long id);

    @Query("""
        SELECT p FROM Pago p
        JOIN FETCH p.factura f
        WHERE (:facturaId IS NULL OR f.id = :facturaId)
        AND (:medioPago IS NULL OR p.medioPago = :medioPago)
        AND (:fechaDesde IS NULL OR p.fechaPago >= :fechaDesde)
        AND (:fechaHasta IS NULL OR p.fechaPago <= :fechaHasta)
        ORDER BY p.fechaPago DESC, p.id DESC
        """)
    List<Pago> buscar(
            @Param("facturaId") Long facturaId,
            @Param("medioPago") Pago.MedioPago medioPago,
            @Param("fechaDesde") LocalDate fechaDesde,
            @Param("fechaHasta") LocalDate fechaHasta
    );
}
