package com.grupob.banquito.gestioncartera.reporteburo.internal;

import com.grupob.banquito.gestioncartera.reporteburo.EnvioReporte.RegistroRechazado;
import com.grupob.banquito.gestioncartera.reporteburo.EstadoEnvio;
import java.util.List;

public record CargaBuro(String idCarga, EstadoEnvio estado, Integer aceptados, Integer rechazados,
        List<RegistroRechazado> detalleRechazados) {
}
