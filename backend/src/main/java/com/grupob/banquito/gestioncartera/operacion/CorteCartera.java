package com.grupob.banquito.gestioncartera.operacion;

import java.math.BigDecimal;

public record CorteCartera(EstadoCartera estadoCartera, long operaciones, BigDecimal saldoCapital) {
}
