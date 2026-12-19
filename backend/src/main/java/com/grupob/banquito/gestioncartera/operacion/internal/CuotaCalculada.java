package com.grupob.banquito.gestioncartera.operacion.internal;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CuotaCalculada(
        Integer numeroCuota,
        LocalDate fechaVencimiento,
        BigDecimal capital,
        BigDecimal interes,
        BigDecimal seguro,
        BigDecimal saldoPosterior) {

    public BigDecimal valorCuota() {
        return capital.add(interes).add(seguro);
    }
}
