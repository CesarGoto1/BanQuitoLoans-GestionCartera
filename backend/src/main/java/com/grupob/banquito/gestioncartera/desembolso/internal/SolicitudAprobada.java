package com.grupob.banquito.gestioncartera.desembolso.internal;

import com.grupob.banquito.gestioncartera.operacion.SistemaAmortizacion;
import java.math.BigDecimal;
import java.util.UUID;

public record SolicitudAprobada(
        Integer idSolicitud,
        Integer idCliente,
        String cedulaCliente,
        BigDecimal montoAprobado,
        Integer plazoMeses,
        BigDecimal teaAsignada,
        SistemaAmortizacion sistemaAmortizacion,
        UUID uuidDecision,
        UUID uuidDictamenRiesgo) {
}
