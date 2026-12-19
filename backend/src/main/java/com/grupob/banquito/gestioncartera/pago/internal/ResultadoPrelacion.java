package com.grupob.banquito.gestioncartera.pago.internal;

import com.grupob.banquito.gestioncartera.operacion.AplicacionCuota;
import java.math.BigDecimal;
import java.util.List;

public record ResultadoPrelacion(List<AplicacionCuota> aplicaciones, BigDecimal excedente) {
}
