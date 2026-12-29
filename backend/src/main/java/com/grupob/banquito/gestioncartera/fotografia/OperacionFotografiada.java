package com.grupob.banquito.gestioncartera.fotografia;

import com.grupob.banquito.gestioncartera.operacion.EstadoCartera;
import com.grupob.banquito.gestioncartera.operacion.SistemaAmortizacion;
import java.math.BigDecimal;

public record OperacionFotografiada(
        Integer idOperacion,
        String numeroOperacion,
        Integer idCliente,
        String codigoTramo,
        EstadoCartera estadoCartera,
        int diasMora,
        BigDecimal saldoCapital,
        BigDecimal valorProvision,
        BigDecimal interesDevengadoAcumulado,
        BigDecimal moraAcumulada,
        BigDecimal montoOriginal,
        int plazoMeses,
        SistemaAmortizacion sistemaAmortizacion) {
}
