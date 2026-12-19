package com.grupob.banquito.gestioncartera.operacion.internal;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CuotaVigente(Integer numeroCuota, LocalDate fechaVencimiento, BigDecimal capital, BigDecimal interes) {
}
