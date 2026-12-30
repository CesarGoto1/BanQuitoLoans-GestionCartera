package com.grupob.banquito.gestioncartera.fotografia;

import java.time.LocalDate;
import java.util.List;

public record FotografiaDia(LocalDate fechaCorte, boolean confirmada, List<OperacionFotografiada> operaciones) {
}
