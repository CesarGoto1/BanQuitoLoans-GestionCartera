package com.grupob.banquito.gestioncartera.reporteburo;

import java.time.YearMonth;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ReporteBuroService {

    ReporteBuro generar(YearMonth periodo);

    EnvioReporte enviar(YearMonth periodo, String usuario);

    EnvioReporte actualizar(Integer idEnvio, String usuario);

    Page<EnvioReporte> listarEnvios(Pageable paginacion);
}
