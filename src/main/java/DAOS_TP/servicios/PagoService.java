package DAOS_TP.servicios;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import DAOS_TP.entidades.Pago;
import DAOS_TP.excepciones.Excepcion;

/**
 * @author Elián Montenegro
 */
public interface PagoService {

    Pago registrar(
            Long facturaId,
            LocalDate fechaPago,
            Pago.MedioPago medioPago,
            BigDecimal importePagado,
            BigDecimal interes
    ) throws Excepcion;

    Pago getById(Long id) throws Excepcion;

    Optional<Pago> buscarPorFacturaId(Long facturaId);

    List<Pago> buscar(
            Long facturaId,
            Pago.MedioPago medioPago,
            LocalDate fechaDesde,
            LocalDate fechaHasta
    ) throws Excepcion;
}
