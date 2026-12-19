package com.grupob.banquito.gestioncartera.pago;

import java.math.BigDecimal;

public record DetalleAplicado(
        Integer numeroCuota,
        BigDecimal aplicadoSeguro,
        BigDecimal aplicadoMora,
        BigDecimal aplicadoInteres,
        BigDecimal aplicadoCapital,
        BigDecimal anticipado) {
}
