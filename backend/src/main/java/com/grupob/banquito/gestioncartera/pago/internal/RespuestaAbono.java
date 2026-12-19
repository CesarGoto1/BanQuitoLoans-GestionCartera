package com.grupob.banquito.gestioncartera.pago.internal;

import com.grupob.banquito.gestioncartera.operacion.ModalidadAbono;
import com.grupob.banquito.gestioncartera.pago.ResultadoPago;
import java.math.BigDecimal;
import java.util.List;

public record RespuestaAbono(
        String numeroOperacion,
        boolean aplicadoComoPago,
        ModalidadAbono modalidad,
        BigDecimal interesLiquidado,
        BigDecimal capitalAbonado,
        BigDecimal saldoAnterior,
        BigDecimal saldoNuevo,
        List<RespuestaCuotaComparada> tablaAnterior,
        List<RespuestaCuotaComparada> tablaNueva,
        ResultadoPago pago) {
}
