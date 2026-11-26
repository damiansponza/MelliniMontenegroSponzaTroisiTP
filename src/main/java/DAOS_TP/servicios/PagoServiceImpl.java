package DAOS_TP.servicios;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import DAOS_TP.accesoDatos.IFacturaRepo;
import DAOS_TP.accesoDatos.IPagoRepo;
import DAOS_TP.entidades.Factura;
import DAOS_TP.entidades.Pago;
import DAOS_TP.excepciones.Excepcion;

/**
 * @author Elián Montenegro
 */
@Service
@Transactional(readOnly = true)
public class PagoServiceImpl implements PagoService {

    @Autowired
    private IPagoRepo repo;

    @Autowired
    private IFacturaRepo facturaRepo;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Pago registrar(
            Long facturaId,
            LocalDate fechaPago,
            Pago.MedioPago medioPago,
            BigDecimal importePagado,
            BigDecimal interes) throws Excepcion {

        if (facturaId == null || facturaId <= 0) {
            throw new Excepcion("facturaId", "Debe indicar un identificador de factura válido.", 400);
        }

        if (medioPago == null) {
            throw new Excepcion("medioPago", "El medio de pago es obligatorio.", 400);
        }

        if (importePagado == null || importePagado.compareTo(BigDecimal.ZERO) <= 0) {
            throw new Excepcion("importePagado", "El importe pagado debe ser mayor que cero.", 400);
        }

        if (interes == null || interes.compareTo(BigDecimal.ZERO) < 0) {
            throw new Excepcion("interes", "El interés debe ser mayor o igual a cero.", 400);
        }

        Factura factura = facturaRepo.findById(facturaId)
                .orElseThrow(() -> new Excepcion(
                        "facturaId",
                        "No se encontró la factura asociada.",
                        404
                ));

        actualizarEstadoVencida(factura);

        if (factura.getEstado() == Factura.Estado.ANULADA) {
            throw new Excepcion(
                    "facturaId",
                    "No se pueden registrar pagos de facturas anuladas.",
                    409
            );
        }

        if (factura.getEstado() == Factura.Estado.PAGADA || repo.existsByFactura_Id(facturaId)) {
            throw new Excepcion(
                    "facturaId",
                    "La factura ya se encuentra pagada y no admite más de un pago.",
                    409
            );
        }

        if (factura.getEstado() != Factura.Estado.PENDIENTE &&
                factura.getEstado() != Factura.Estado.VENCIDA) {
            throw new Excepcion(
                    "facturaId",
                    "La factura debe encontrarse pendiente o vencida para registrar su pago.",
                    409
            );
        }

        if (fechaPago == null) {
            fechaPago = LocalDate.now();
        }

        if (fechaPago.isAfter(LocalDate.now())) {
            throw new Excepcion(
                    "fechaPago",
                    "La fecha de pago no puede ser futura.",
                    400
            );
        }

        if (factura.getFechaEmision() != null && fechaPago.isBefore(factura.getFechaEmision())) {
            throw new Excepcion(
                    "fechaPago",
                    "La fecha de pago debe ser igual o posterior a la fecha de emisión de la factura.",
                    400
            );
        }

        BigDecimal importeEsperado = factura.getImporte().add(interes);

        if (importePagado.compareTo(importeEsperado) < 0) {
            throw new Excepcion(
                    "importePagado",
                    "No se admiten pagos parciales. El importe pagado debe ser igual al importe de la factura más el interés (" + importeEsperado + ").",
                    400
            );
        }

        if (importePagado.compareTo(importeEsperado) > 0) {
            throw new Excepcion(
                    "importePagado",
                    "El importe pagado debe ser exactamente igual al importe de la factura más el interés (" + importeEsperado + ").",
                    400
            );
        }

        Pago pago = new Pago();
        pago.setFactura(factura);
        pago.setFechaPago(fechaPago);
        pago.setMedioPago(medioPago);
        pago.setImportePagado(importePagado);
        pago.setInteres(interes);

        factura.setEstado(Factura.Estado.PAGADA);
        factura.setPago(pago);

        facturaRepo.save(factura);
        return repo.save(pago);
    }

    @Override
    public Pago getById(Long id) throws Excepcion {

        return repo.buscarPorIdConFactura(id)
                .orElseThrow(() -> new Excepcion(
                        "id",
                        "No se encontró el pago solicitado.",
                        404
                ));
    }

    @Override
    public Optional<Pago> buscarPorFacturaId(Long facturaId) {
        if (facturaId == null) {
            return Optional.empty();
        }
        return repo.findByFactura_Id(facturaId);
    }

    @Override
    public List<Pago> buscar(
            Long facturaId,
            Pago.MedioPago medioPago,
            LocalDate fechaDesde,
            LocalDate fechaHasta) throws Excepcion {

        if (fechaDesde != null && fechaHasta != null && fechaDesde.isAfter(fechaHasta)) {
            throw new Excepcion(
                    "fechaDesde",
                    "La fecha desde no puede ser posterior a la fecha hasta.",
                    400
            );
        }

        return repo.buscar(facturaId, medioPago, fechaDesde, fechaHasta);
    }

    private void actualizarEstadoVencida(Factura factura) {

        if (factura.getEstado() == Factura.Estado.PENDIENTE &&
                factura.getFechaVencimiento() != null &&
                LocalDate.now().isAfter(factura.getFechaVencimiento())) {

            factura.setEstado(Factura.Estado.VENCIDA);
        }
    }
}
