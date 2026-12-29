package com.grupob.banquito.gestioncartera.fotografia;

import java.time.LocalDate;

public record ResultadoRegistroFotografia(LocalDate fechaCorte, int operaciones, boolean repetida) {
}
