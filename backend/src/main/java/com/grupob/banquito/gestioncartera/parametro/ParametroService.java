package com.grupob.banquito.gestioncartera.parametro;

import java.math.BigDecimal;
import java.time.LocalDate;

public interface ParametroService {

    BigDecimal obtenerValor(CodigoParametro codigoParametro, LocalDate fecha);
}
