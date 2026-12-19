package com.grupob.banquito.gestioncartera.pago.internal;

import com.grupob.banquito.gestioncartera.pago.ResultadoPago;

public record RespuestaCancelacion(RespuestaLiquidacion liquidacion, ResultadoPago pago) {
}
