package com.grupob.banquito.gestioncartera.operacion;

import java.math.BigDecimal;

public record AplicacionCuota(
        Integer idCuota,
        Integer numeroCuota,
        BigDecimal seguro,
        BigDecimal mora,
        BigDecimal interes,
        BigDecimal capital,
        boolean anticipada) {

    public BigDecimal total() {
        return seguro.add(mora).add(interes).add(capital);
    }
}
