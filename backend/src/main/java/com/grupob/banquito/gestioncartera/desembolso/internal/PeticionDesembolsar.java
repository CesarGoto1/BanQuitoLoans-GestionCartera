package com.grupob.banquito.gestioncartera.desembolso.internal;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record PeticionDesembolsar(
        @NotNull(message = "El id de la solicitud es obligatorio.")
        @Positive(message = "El id de la solicitud debe ser positivo.") Integer idSolicitud) {
}
