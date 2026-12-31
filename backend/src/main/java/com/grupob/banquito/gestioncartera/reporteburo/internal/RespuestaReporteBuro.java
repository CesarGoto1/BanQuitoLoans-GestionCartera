package com.grupob.banquito.gestioncartera.reporteburo.internal;

import com.grupob.banquito.gestioncartera.reporteburo.ReporteBuro;
import java.math.BigDecimal;
import java.time.LocalDate;

public record RespuestaReporteBuro(
        String periodo,
        String nombreArchivo,
        LocalDate fechaCorte,
        int registros,
        int vigentes,
        int vencidas,
        int castigadas,
        int canceladas,
        BigDecimal saldoPendiente,
        BigDecimal montoCastigado) {

    static RespuestaReporteBuro desde(ReporteBuro reporte) {
        ReporteBuro.ResumenReporte resumen = reporte.resumen();
        return new RespuestaReporteBuro(reporte.periodo(), reporte.nombreArchivo(), reporte.fechaCorte(), resumen.registros(),
                resumen.vigentes(), resumen.vencidas(), resumen.castigadas(), resumen.canceladas(), resumen.saldoPendiente(),
                resumen.montoCastigado());
    }
}
