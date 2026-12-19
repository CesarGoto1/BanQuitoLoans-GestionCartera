package com.grupob.banquito.gestioncartera.desembolso;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record ResultadoDesembolso(
        String numeroOperacion,
        Integer idSolicitud,
        String cedulaCliente,
        String cuentaDestino,
        BigDecimal montoAprobado,
        BigDecimal seguroMensual,
        BigDecimal contribucionSolca,
        BigDecimal montoNeto,
        LocalDate fechaDesembolso,
        String estadoInstruccion,
        UUID uuidInstruccion,
        UUID uuidTransaccionCuentas,
        boolean repetido) {
}
