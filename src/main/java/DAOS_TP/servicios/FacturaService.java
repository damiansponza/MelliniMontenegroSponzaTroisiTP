
package DAOS_TP.servicios;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import DAOS_TP.entidades.Factura;
import DAOS_TP.excepciones.Excepcion;

public interface FacturaService {

    Factura emitir(
            Long numeroContrato,
            String periodo,
            String concepto,
            LocalDate fechaEmision,
            LocalDate fechaVencimiento,
            BigDecimal importe
    ) throws Excepcion;

    Factura getById(Long id) throws Excepcion;

    List<Factura> buscar(
            Long numeroContrato,
            String periodo,
            Factura.Estado estado
    ) throws Excepcion;

    Factura anular(Long id) throws Excepcion;
}
