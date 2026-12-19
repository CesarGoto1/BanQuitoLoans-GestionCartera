package com.grupob.banquito.gestioncartera.pago;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record PagoRecibido(
        UUID uuidCobro,
        Integer idOperacion,
        BigDecimal monto,
        OrigenPago origenPago,
        LocalDate fechaPago,
        String usuario) {
}
