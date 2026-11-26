package DAOS_TP.presentacion.ciudades.pagos;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import DAOS_TP.entidades.Pago;

/**
 * @author Elián Montenegro
 */
public class PagoDTO {

    @NotNull(message = "Debe indicar el identificador de la factura asociada.")
    @Positive(message = "El identificador de la factura debe ser mayor que cero.")
    private Long facturaId;

    private LocalDate fechaPago;

    @NotNull(message = "Debe indicar el medio de pago (TRANSFERENCIA, EFECTIVO, DEBITO, CREDITO u OTROS).")
    private Pago.MedioPago medioPago;

    @NotNull(message = "El importe pagado es obligatorio.")
    @DecimalMin(value = "0.01", message = "El importe pagado debe ser mayor que cero.")
    @Digits(integer = 10, fraction = 2, message = "El importe pagado admite hasta 10 enteros y 2 decimales.")
    private BigDecimal importePagado;

    @NotNull(message = "El interés es obligatorio (informar 0 cuando no corresponda).")
    @DecimalMin(value = "0.00", message = "El interés debe ser mayor o igual a cero.")
    @Digits(integer = 10, fraction = 2, message = "El interés admite hasta 10 enteros y 2 decimales.")
    private BigDecimal interes;

    public Long getFacturaId() {
        return facturaId;
    }

    public void setFacturaId(Long facturaId) {
        this.facturaId = facturaId;
    }

    public LocalDate getFechaPago() {
        return fechaPago;
    }

    public void setFechaPago(LocalDate fechaPago) {
        this.fechaPago = fechaPago;
    }

    public Pago.MedioPago getMedioPago() {
        return medioPago;
    }

    public void setMedioPago(Pago.MedioPago medioPago) {
        this.medioPago = medioPago;
    }

    public BigDecimal getImportePagado() {
        return importePagado;
    }

    public void setImportePagado(BigDecimal importePagado) {
        this.importePagado = importePagado;
    }

    public BigDecimal getInteres() {
        return interes;
    }

    public void setInteres(BigDecimal interes) {
        this.interes = interes;
    }
}
