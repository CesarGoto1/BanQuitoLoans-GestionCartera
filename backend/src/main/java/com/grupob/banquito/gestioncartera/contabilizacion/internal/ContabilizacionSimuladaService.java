package com.grupob.banquito.gestioncartera.contabilizacion.internal;

import com.grupob.banquito.gestioncartera.contabilizacion.ContabilizacionService;
import com.grupob.banquito.gestioncartera.contabilizacion.ResultadoContabilizacion;
import java.time.LocalDate;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

@Service
@ConditionalOnProperty(name = "gestioncartera.integracion.contabilidadeod", havingValue = "simulada", matchIfMissing = true)
class ContabilizacionSimuladaService implements ContabilizacionService {

    @Override
    public ResultadoContabilizacion contabilizarDia(LocalDate fecha) {
        return new ResultadoContabilizacion(0, 0);
    }
}
