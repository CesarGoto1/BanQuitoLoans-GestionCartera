package com.grupob.banquito.gestioncartera.operacion;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record OperacionNueva(
        Integer idSolicitud,
        UUID uuidDecision,
        Integer idCliente,
        String cedulaCliente,
        String cuentaDestino,
        BigDecimal montoAprobado,
        Integer plazoMeses,
        SistemaAmortizacion sistemaAmortizacion,
        BigDecimal teaAsignada,
        BigDecimal factorSeguro,
        BigDecimal porcentajeSolca,
        LocalDate fechaDesembolso,
        UUID uuidDictamenRiesgo) {

    public OperacionNueva(Integer idSolicitud, UUID uuidDecision, Integer idCliente, String cedulaCliente, String cuentaDestino,
            BigDecimal montoAprobado, Integer plazoMeses, SistemaAmortizacion sistemaAmortizacion, BigDecimal teaAsignada,
            BigDecimal factorSeguro, BigDecimal porcentajeSolca, LocalDate fechaDesembolso) {
        this(idSolicitud, uuidDecision, idCliente, cedulaCliente, cuentaDestino, montoAprobado, plazoMeses, sistemaAmortizacion,
                teaAsignada, factorSeguro, porcentajeSolca, fechaDesembolso, null);
    }
}
