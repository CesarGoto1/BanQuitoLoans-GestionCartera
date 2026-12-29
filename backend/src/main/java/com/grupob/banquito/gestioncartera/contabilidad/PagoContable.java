package com.grupob.banquito.gestioncartera.contabilidad;

import java.math.BigDecimal;
import java.time.LocalDate;

public record PagoContable(
        String clavePago,
        Integer idOperacion,
        String numeroOperacion,
        LocalDate fecha,
        String estadoCartera,
        BigDecimal capital,
        BigDecimal interes,
        BigDecimal mora,
        BigDecimal seguro,
        boolean esRecuperacion,
        String usuario) {
}
