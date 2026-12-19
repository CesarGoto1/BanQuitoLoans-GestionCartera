package com.grupob.banquito.gestioncartera.operacion.internal;

import com.grupob.banquito.gestioncartera.operacion.CuotaOperacion;
import com.grupob.banquito.gestioncartera.operacion.EstadoCuota;
import java.math.BigDecimal;
import java.time.LocalDate;

public record RespuestaCuota(
        Integer numeroCuota,
        LocalDate fechaVencimiento,
        BigDecimal valorCapital,
        BigDecimal valorInteres,
        BigDecimal valorSeguro,
        BigDecimal valorCuota,
        BigDecimal moraAcumulada,
        BigDecimal valorPagado,
        BigDecimal valorPendiente,
        EstadoCuota estadoCuota,
        BigDecimal saldoCapitalPosterior,
        LocalDate fechaPagoCompleto) {

    public static RespuestaCuota desde(CuotaOperacion cuota) {
        BigDecimal pagado = cuota.capitalPagado().add(cuota.interesPagado()).add(cuota.seguroPagado()).add(cuota.moraPagada());
        BigDecimal pendiente = cuota.estaPendiente() ? cuota.totalPendiente() : BigDecimal.ZERO;
        return new RespuestaCuota(cuota.numeroCuota(), cuota.fechaVencimiento(), cuota.valorCapital(), cuota.valorInteres(),
                cuota.valorSeguro(), cuota.valorCuota(), cuota.moraAcumulada(), pagado, pendiente, cuota.estadoCuota(),
                cuota.saldoCapitalPosterior(), cuota.fechaPagoCompleto());
    }
}
