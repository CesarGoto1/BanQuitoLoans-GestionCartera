package com.grupob.banquito.gestioncartera.pago.internal;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import java.math.BigDecimal;
import java.util.UUID;

public record PeticionCancelarOperacion(
        @NotNull(message = "La clave de idempotencia es obligatoria.") UUID claveIdempotencia,
        @NotNull(message = "El valor de cancelación es obligatorio.")
        @PositiveOrZero(message = "El valor de cancelación no puede ser negativo.")
        @Digits(integer = 8, fraction = 2, message = "El valor admite hasta 2 decimales.") BigDecimal valorCancelacion) {
}
