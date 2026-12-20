package com.grupob.banquito.gestioncartera.contabilizacion;

import java.time.LocalDate;

public interface ContabilizacionService {

    ResultadoContabilizacion contabilizarDia(LocalDate fecha);
}
