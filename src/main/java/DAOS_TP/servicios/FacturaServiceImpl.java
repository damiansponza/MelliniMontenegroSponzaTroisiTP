
package DAOS_TP.servicios;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.format.DateTimeParseException;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import DAOS_TP.accesoDatos.IFacturaRepo;
import DAOS_TP.accesoDatos.IContratoRepo;
import DAOS_TP.entidades.Contrato;
import DAOS_TP.entidades.Factura;
import DAOS_TP.excepciones.Excepcion;

@Service
@Transactional(readOnly = true)
public class FacturaServiceImpl implements FacturaService {

    @Autowired
    private IFacturaRepo repo;

    @Autowired
    private IContratoRepo contratoRepo;

    @Override
    @Transactional(rollbackFor = Excepcion.class)
    public Factura emitir(
            Long numeroContrato,
            String periodo,
            String concepto,
            LocalDate fechaEmision,
            LocalDate fechaVencimiento,
            BigDecimal importe) throws Excepcion {

        if (numeroContrato == null) {
            throw new Excepcion("contrato", "Debe indicar el contrato.", 400);
        }

        Contrato contrato = contratoRepo.findById(numeroContrato)
                .orElseThrow(() -> new Excepcion(
                        "contrato",
                        "El contrato no existe.",
                        404
                ));

        if (contrato.isEliminado()) {
            throw new Excepcion("contrato", "El contrato está eliminado.", 400);
        }

        if (contrato.getEstado() != Contrato.Estado.ACTIVO) {
            throw new Excepcion("contrato", "El contrato no está activo.", 400);
        }

        YearMonth mes = validarPeriodo(periodo);

        if (contrato.getFechaInicio() == null ||
                contrato.getDuracionMeses() == null ||
                contrato.getDuracionMeses() <= 0 ||
                contrato.getFechaFin() == null) {

            throw new Excepcion(
                    "contrato",
                    "El contrato no tiene una vigencia válida.",
                    400
            );
        }

        LocalDate inicioContrato = convertirFecha(contrato.getFechaInicio());
        LocalDate finContrato = convertirFecha(contrato.getFechaFin());

        if (mes.atEndOfMonth().isBefore(inicioContrato) ||
                mes.atDay(1).isAfter(finContrato)) {

            throw new Excepcion(
                    "periodo",
                    "El período no está comprendido en la vigencia del contrato.",
                    400
            );
        }

        boolean mensual = importe == null;

        if (mensual) {

            if (repo.existsByContrato_NumeroAndPeriodoAndFacturacionMensualTrueAndEstadoNot(
                    numeroContrato, periodo, Factura.Estado.ANULADA)) {

                throw new Excepcion(
                        "periodo",
                        "Ya existe una factura mensual no anulada para ese contrato y período.",
                        409
                );
            }

            importe = contrato.getImporteMensual();
        }

        if (importe == null || importe.compareTo(BigDecimal.ZERO) <= 0) {
            throw new Excepcion(
                    "importe",
                    "El importe debe ser mayor que cero.",
                    400
            );
        }

        if (fechaEmision == null) {
            fechaEmision = LocalDate.now();
        }

        if (fechaVencimiento == null) {

            Integer dia = contrato.getDiaVencimiento();

            if (dia == null || dia < 1 || dia > 31) {
                throw new Excepcion(
                        "diaVencimiento",
                        "El contrato no tiene un día de vencimiento válido.",
                        400
                );
            }

            fechaVencimiento = mes.atDay(
                    Math.min(dia, mes.lengthOfMonth())
            );
        }

        if (fechaEmision.isAfter(fechaVencimiento)) {
            throw new Excepcion(
                    "fechaEmision",
                    "La fecha de emisión no puede ser posterior al vencimiento.",
                    400
            );
        }

        Factura factura = new Factura();

        factura.setContrato(contrato);
        factura.setPeriodo(periodo);
        factura.setConcepto(concepto);
        factura.setFechaEmision(fechaEmision);
        factura.setFechaVencimiento(fechaVencimiento);
        factura.setImporte(importe);
        factura.setFacturacionMensual(mensual);
        factura.setEstado(Factura.Estado.PENDIENTE);

        return repo.save(factura);
    }

    @Override
    public Factura getById(Long id) throws Excepcion {

        Factura factura = repo.findById(id)
                .orElseThrow(() -> new Excepcion(
                        "id",
                        "No se encontró la factura.",
                        404
                ));

        actualizarEstadoVencida(factura);

        return factura;
    }

    @Override
    public List<Factura> buscar(
            Long numeroContrato,
            String periodo,
            Factura.Estado estado) throws Excepcion {

        if (periodo != null && !periodo.isBlank()) {
            validarPeriodo(periodo);
        } else {
            periodo = null;
        }

        List<Factura> facturas = repo.buscar(
                numeroContrato,
                periodo,
                null
        );

        for (Factura factura : facturas) {
            actualizarEstadoVencida(factura);
        }

        if (estado != null) {
            return facturas.stream()
                    .filter(f -> f.getEstado() == estado)
                    .toList();
        }

        return facturas;
    }

    @Override
    @Transactional(rollbackFor = Excepcion.class)
    public Factura anular(Long id) throws Excepcion {

        Factura factura = repo.findById(id)
                .orElseThrow(() -> new Excepcion(
                        "id",
                        "No se encontró la factura.",
                        404
                ));

        actualizarEstadoVencida(factura);

        if (factura.getEstado() != Factura.Estado.PENDIENTE &&
                factura.getEstado() != Factura.Estado.VENCIDA) {

            throw new Excepcion(
                    "estado",
                    "Solo se pueden anular facturas pendientes o vencidas.",
                    409
            );
        }

        factura.setEstado(Factura.Estado.ANULADA);

        return repo.save(factura);
    }

    private YearMonth validarPeriodo(String periodo) throws Excepcion {

        if (periodo == null || !periodo.matches("\\d{4}-\\d{2}")) {
            throw new Excepcion(
                    "periodo",
                    "El período debe tener el formato AAAA-MM.",
                    400
            );
        }

        try {
            return YearMonth.parse(periodo);
        } catch (DateTimeParseException e) {
            throw new Excepcion(
                    "periodo",
                    "El período ingresado no es válido.",
                    400
            );
        }
    }

    private LocalDate convertirFecha(java.util.Date fecha) {

        return java.time.Instant.ofEpochMilli(fecha.getTime())
                .atZone(ZoneId.systemDefault())
                .toLocalDate();
    }

    private void actualizarEstadoVencida(Factura factura) {

        if (factura.getEstado() == Factura.Estado.PENDIENTE &&
                factura.getFechaVencimiento() != null &&
                LocalDate.now().isAfter(factura.getFechaVencimiento())) {

            factura.setEstado(Factura.Estado.VENCIDA);
        }
    }
}
