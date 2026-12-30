package com.grupob.banquito.gestioncartera.contabilidad;

import java.math.BigDecimal;
import java.time.LocalDate;

public record SolucionSaludContable(
        String clave,
        Integer idOperacion,
        String numeroOperacion,
        LocalDate fecha,
        String descripcion,
        String estadoAnterior,
        BigDecimal capitalAnterior,
        BigDecimal interes,
        BigDecimal mora,
        BigDecimal seguro,
        String usuario) {
}
