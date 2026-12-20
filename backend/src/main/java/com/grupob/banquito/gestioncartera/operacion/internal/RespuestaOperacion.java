package com.grupob.banquito.gestioncartera.operacion.internal;

import com.grupob.banquito.gestioncartera.operacion.DatosOperacion;
import com.grupob.banquito.gestioncartera.operacion.EstadoCartera;
import com.grupob.banquito.gestioncartera.operacion.SistemaAmortizacion;
import java.math.BigDecimal;
import java.time.LocalDate;

public record RespuestaOperacion(
        String numeroOperacion,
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
        LocalDate fechaCastigo,
        Integer idOperacion) {

    public static RespuestaOperacion desde(DatosOperacion operacion) {
        return new RespuestaOperacion(operacion.numeroOperacion(), operacion.cedulaCliente(), operacion.cuentaDestino(),
                operacion.montoAprobado(), operacion.plazoMeses(), operacion.sistemaAmortizacion(), operacion.teaAsignada(),
                operacion.tasaNominal(), operacion.tasaMensual(), operacion.seguroMensual(), operacion.contribucionSolca(),
                operacion.montoNeto(), operacion.saldoCapital(), operacion.diasMora(), operacion.estadoCartera(),
                operacion.fechaDesembolso(), operacion.fechaCancelacion(), operacion.fechaCastigo(), operacion.idOperacion());
    }
}
