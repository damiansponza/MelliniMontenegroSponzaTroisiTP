package DAOS_TP.presentacion.ciudades.pagos;

import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

import DAOS_TP.entidades.Pago;

/**
 * Permite filtrar por medioPago sin distinción de mayúsculas/minúsculas ni tildes en Query Params.
 * @author Elián Montenegro
 */
@Component
public class StringToMedioPagoConverter implements Converter<String, Pago.MedioPago> {

    @Override
    public Pago.MedioPago convert(String source) {
        return Pago.MedioPago.fromString(source);
    }
}
