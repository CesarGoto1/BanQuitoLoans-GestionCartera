package com.grupob.banquito.gestioncartera.pago.internal;

import java.math.BigDecimal;
import java.time.LocalDate;

public record RespuestaLiquidacion(
        String numeroOperacion,
        LocalDate fechaNegocio,
        BigDecimal capitalInsoluto,
        BigDecimal interesDevengado,
        BigDecimal seguroVencido,
        BigDecimal interesVencido,
        BigDecimal moraVencida,
        BigDecimal valorCancelacion) {
}
