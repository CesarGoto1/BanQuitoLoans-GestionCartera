package com.grupob.banquito.gestioncartera.reporteburo;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record ReporteBuro(
        String periodo,
        String entidad,
        String nombreArchivo,
        LocalDate fechaCorte,
        ResumenReporte resumen,
        List<String> lineas) {

    public record ResumenReporte(int registros, int vigentes, int vencidas, int castigadas, int canceladas,
            BigDecimal saldoPendiente, BigDecimal montoCastigado) {
    }

    public String contenido() {
        return lineas.isEmpty() ? "" : String.join("\n", lineas) + "\n";
    }
}
