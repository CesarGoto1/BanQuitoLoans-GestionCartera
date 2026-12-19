package com.grupob.banquito.gestioncartera.pago.internal;

import com.grupob.banquito.gestioncartera.operacion.AplicacionCuota;
import java.math.BigDecimal;

public record MovimientoPago(
        Integer idCuota,
        BigDecimal aplicadoSeguro,
        BigDecimal aplicadoMora,
        BigDecimal aplicadoInteres,
        BigDecimal aplicadoCapital,
        BigDecimal anticipado) {

    public static MovimientoPago desde(AplicacionCuota aplicacion) {
        if (aplicacion.anticipada()) {
            return new MovimientoPago(aplicacion.idCuota(), BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO,
                    aplicacion.total());
        }
        return new MovimientoPago(aplicacion.idCuota(), aplicacion.seguro(), aplicacion.mora(), aplicacion.interes(),
                aplicacion.capital(), BigDecimal.ZERO);
    }

    public static MovimientoPago sinCuota(BigDecimal interes, BigDecimal capital) {
        return new MovimientoPago(null, BigDecimal.ZERO, BigDecimal.ZERO, interes, capital, BigDecimal.ZERO);
    }

    public BigDecimal total() {
        return aplicadoSeguro.add(aplicadoMora).add(aplicadoInteres).add(aplicadoCapital).add(anticipado);
    }
}
