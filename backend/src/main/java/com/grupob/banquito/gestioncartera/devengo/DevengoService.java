package com.grupob.banquito.gestioncartera.devengo;

import java.time.LocalDate;

public interface DevengoService {

    ResultadoDevengo ejecutar(LocalDate fecha, String usuario);
}
