package com.grupob.banquito.gestioncartera.devengo;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ResultadoDevengo(
        LocalDate fecha,
        int operacionesProcesadas,
        BigDecimal interesReconocido,
        BigDecimal interesCuentasOrden,
        BigDecimal ajustesDevengo) {
}
