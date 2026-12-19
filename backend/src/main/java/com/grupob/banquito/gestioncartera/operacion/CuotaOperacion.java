package com.grupob.banquito.gestioncartera.operacion;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

public record CuotaOperacion(
        Integer idCuota,
        Integer idOperacion,
        Integer numeroCuota,
        LocalDate fechaVencimiento,
        BigDecimal valorCapital,
        BigDecimal valorInteres,
        BigDecimal valorSeguro,
        BigDecimal moraAcumulada,
        BigDecimal capitalPagado,
        BigDecimal interesPagado,
        BigDecimal seguroPagado,
        BigDecimal moraPagada,
        EstadoCuota estadoCuota,
        BigDecimal saldoCapitalPosterior,
        LocalDate fechaPagoCompleto) {

    public BigDecimal seguroPendiente() {
        return valorSeguro.subtract(seguroPagado);
    }

    public BigDecimal moraPendiente() {
        return moraAcumulada.setScale(2, RoundingMode.DOWN).subtract(moraPagada).max(BigDecimal.ZERO);
    }

    public BigDecimal interesPendiente() {
        return valorInteres.subtract(interesPagado);
    }

    public BigDecimal capitalPendiente() {
        return valorCapital.subtract(capitalPagado);
    }

    public BigDecimal totalPendiente() {
        return seguroPendiente().add(moraPendiente()).add(interesPendiente()).add(capitalPendiente());
    }

    public BigDecimal valorCuota() {
        return valorCapital.add(valorInteres).add(valorSeguro);
    }

    public boolean estaPendiente() {
        return estadoCuota == EstadoCuota.PENDIENTE || estadoCuota == EstadoCuota.PAGO_PARCIAL;
    }

    public boolean estaVencida(LocalDate fecha) {
        return estaPendiente() && fechaVencimiento.isBefore(fecha);
    }
}
