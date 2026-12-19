package com.grupob.banquito.gestioncartera.pago.internal;

import com.grupob.banquito.gestioncartera.operacion.ModalidadAbono;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.util.UUID;

public record PeticionRegistrarAbono(
        @NotNull(message = "La clave de idempotencia es obligatoria.") UUID claveIdempotencia,
        @NotNull(message = "El monto es obligatorio.")
        @Positive(message = "El monto debe ser mayor a cero.")
        @Digits(integer = 8, fraction = 2, message = "El monto admite hasta 2 decimales.") BigDecimal monto,
        @NotNull(message = "La modalidad es obligatoria (DISMINUIR_CUOTA o DISMINUIR_PLAZO).") ModalidadAbono modalidad) {
}
