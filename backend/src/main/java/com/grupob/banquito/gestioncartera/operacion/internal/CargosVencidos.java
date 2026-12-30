package com.grupob.banquito.gestioncartera.operacion.internal;

import java.math.BigDecimal;

record CargosVencidos(BigDecimal interes, BigDecimal mora, BigDecimal seguro) {

    static final CargosVencidos NINGUNO = new CargosVencidos(BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO);

    CargosVencidos sumar(CargosVencidos otros) {
        return new CargosVencidos(interes.add(otros.interes), mora.add(otros.mora), seguro.add(otros.seguro));
    }

    BigDecimal total() {
        return interes.add(mora).add(seguro);
    }
}
