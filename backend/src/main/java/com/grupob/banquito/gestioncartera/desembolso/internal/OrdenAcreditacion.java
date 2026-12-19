package com.grupob.banquito.gestioncartera.desembolso.internal;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record OrdenAcreditacion(
        String version,
        String numeroOperacion,
        String cedulaCliente,
        String cuentaDestino,
        BigDecimal montoAprobado,
        BigDecimal contribucionSolca,
        BigDecimal montoNeto,
        LocalDate fechaDesembolso,
        String claveIdempotencia,
        UUID uuidInstruccion) {
}
