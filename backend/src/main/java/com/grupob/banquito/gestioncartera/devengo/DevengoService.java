package com.grupob.banquito.gestioncartera.devengo;

import java.time.LocalDate;
import java.util.List;

public interface DevengoService {

    ResultadoDevengo ejecutar(LocalDate fecha, String usuario);

    List<InteresAcumulado> listarInteresAcumulado(LocalDate fecha);
}
