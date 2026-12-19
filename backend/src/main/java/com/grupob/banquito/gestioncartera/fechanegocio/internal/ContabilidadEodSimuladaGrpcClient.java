package com.grupob.banquito.gestioncartera.fechanegocio.internal;

import com.grupob.banquito.gestioncartera.fechanegocio.FechaNegocioService;
import java.time.LocalDate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

@Service
@ConditionalOnProperty(name = "gestioncartera.integracion.contabilidadeod", havingValue = "simulada", matchIfMissing = true)
public class ContabilidadEodSimuladaGrpcClient implements FechaNegocioService {

    private final LocalDate fechaNegocio;

    public ContabilidadEodSimuladaGrpcClient(@Value("${gestioncartera.simulacion.fecha-negocio}") LocalDate fechaNegocio) {
        this.fechaNegocio = fechaNegocio;
    }

    @Override
    public LocalDate obtenerFechaActual() {
        return fechaNegocio;
    }
}
