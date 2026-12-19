package com.grupob.banquito.gestioncartera.operacion;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CuotaQueVence(
        Integer idOperacion,
        Integer idCuota,
        BigDecimal valorInteres,
        LocalDate inicioPeriodo,
        LocalDate fechaVencimiento) {
}
