package com.grupob.banquito.gestioncartera.desembolso.internal;

import com.grupob.banquito.gestioncartera.operacion.SistemaAmortizacion;
import java.math.BigDecimal;
import java.util.UUID;

public record SolicitudAprobada(
        Integer idSolicitud,
        Integer idCliente,
        String cedulaCliente,
        String cuentaDestino,
        BigDecimal montoAprobado,
        Integer plazoMeses,
        BigDecimal teaAsignada,
        SistemaAmortizacion sistemaAmortizacion,
        UUID uuidDecision,
        UUID uuidDictamenRiesgo) {

    public SolicitudAprobada(Integer idSolicitud, Integer idCliente, String cedulaCliente, String cuentaDestino,
            BigDecimal montoAprobado, Integer plazoMeses, BigDecimal teaAsignada, SistemaAmortizacion sistemaAmortizacion,
            UUID uuidDecision) {
        this(idSolicitud, idCliente, cedulaCliente, cuentaDestino, montoAprobado, plazoMeses, teaAsignada, sistemaAmortizacion,
                uuidDecision, null);
    }
}
