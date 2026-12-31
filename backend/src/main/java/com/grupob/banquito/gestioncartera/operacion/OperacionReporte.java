package com.grupob.banquito.gestioncartera.operacion;

import java.math.BigDecimal;
import java.time.LocalDate;

public record OperacionReporte(
        Integer idOperacion,
        String numeroOperacion,
        String cedulaCliente,
        BigDecimal montoAprobado,
        LocalDate fechaDesembolso,
        LocalDate fechaCancelacion,
        BigDecimal montoCastigado) {
}
