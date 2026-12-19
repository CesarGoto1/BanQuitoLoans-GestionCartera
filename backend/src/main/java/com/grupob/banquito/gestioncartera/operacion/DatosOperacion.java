package com.grupob.banquito.gestioncartera.operacion;

import java.math.BigDecimal;
import java.time.LocalDate;

public record DatosOperacion(
        Integer idOperacion,
        String numeroOperacion,
        Integer idSolicitud,
        Integer idCliente,
        String cedulaCliente,
        String cuentaDestino,
        BigDecimal montoAprobado,
        Integer plazoMeses,
        SistemaAmortizacion sistemaAmortizacion,
        BigDecimal teaAsignada,
        BigDecimal tasaNominal,
        BigDecimal tasaMensual,
        BigDecimal seguroMensual,
        BigDecimal contribucionSolca,
        BigDecimal montoNeto,
        BigDecimal saldoCapital,
        Integer diasMora,
        EstadoCartera estadoCartera,
        LocalDate fechaDesembolso,
        LocalDate fechaCancelacion,
        LocalDate fechaCastigo) {
}
