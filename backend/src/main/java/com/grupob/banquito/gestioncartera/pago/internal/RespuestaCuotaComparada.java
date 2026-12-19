package com.grupob.banquito.gestioncartera.pago.internal;

import com.grupob.banquito.gestioncartera.operacion.CuotaOperacion;
import com.grupob.banquito.gestioncartera.operacion.EstadoCuota;
import java.math.BigDecimal;
import java.time.LocalDate;

public record RespuestaCuotaComparada(
        Integer numeroCuota,
        LocalDate fechaVencimiento,
        BigDecimal valorCapital,
        BigDecimal valorInteres,
        BigDecimal valorSeguro,
        BigDecimal valorCuota,
        BigDecimal saldoCapitalPosterior,
        EstadoCuota estadoCuota) {

    public static RespuestaCuotaComparada desde(CuotaOperacion cuota) {
        return new RespuestaCuotaComparada(cuota.numeroCuota(), cuota.fechaVencimiento(), cuota.valorCapital(), cuota.valorInteres(),
                cuota.valorSeguro(), cuota.valorCuota(), cuota.saldoCapitalPosterior(), cuota.estadoCuota());
    }
}
