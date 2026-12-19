package com.grupob.banquito.gestioncartera.pago;

import com.grupob.banquito.gestioncartera.operacion.EstadoCartera;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record ResultadoPago(
        Integer idPago,
        Integer idOperacion,
        OrigenPago origenPago,
        BigDecimal montoRecibido,
        BigDecimal montoAplicado,
        BigDecimal excedenteDevuelto,
        LocalDate fechaPago,
        boolean esRecuperacion,
        boolean repetido,
        EstadoCartera estadoCartera,
        List<DetalleAplicado> detalles) {
}
