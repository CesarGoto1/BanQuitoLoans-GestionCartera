package com.grupob.banquito.gestioncartera.fotografia;

import java.time.LocalDate;
import java.util.List;

public interface FotografiaService {

    ResultadoRegistroFotografia registrar(LocalDate fechaCorte, List<ClasificacionFotografia> clasificaciones, String usuario);

    FotografiaDia consultar(LocalDate fechaCorte);
}
