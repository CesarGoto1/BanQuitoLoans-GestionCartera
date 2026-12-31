package com.grupob.banquito.gestioncartera.reporteburo;

import java.time.OffsetDateTime;
import java.util.List;

public record EnvioReporte(
        Integer idEnvio,
        String periodo,
        String nombreArchivo,
        int registros,
        EstadoEnvio estado,
        String idCarga,
        Integer aceptados,
        Integer rechazados,
        String mensaje,
        OffsetDateTime enviadoEn,
        String usuario,
        List<RegistroRechazado> detalleRechazados) {

    public record RegistroRechazado(int linea, String motivo) {
    }
}
