package com.grupob.banquito.gestioncartera.operacion;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CuotaPorCobrar(
        Integer idOperacion,
        String numeroOperacion,
        String cedulaCliente,
        String cuentaDestino,
        Integer numeroCuota,
        LocalDate fechaVencimiento,
        BigDecimal valorPendiente) {
}
