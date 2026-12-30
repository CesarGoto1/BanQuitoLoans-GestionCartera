package com.grupob.banquito.gestioncartera.contabilidad.internal;

import com.grupob.banquito.gestioncartera.contabilidad.DesembolsoContable;
import com.grupob.banquito.gestioncartera.contabilidad.PagoContable;
import com.grupob.banquito.gestioncartera.contabilidad.RegistroContableService;
import com.grupob.banquito.gestioncartera.contabilidad.SolucionSaludContable;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

@Service
@ConditionalOnProperty(name = "gestioncartera.integracion.contabilidadeod", havingValue = "simulada", matchIfMissing = true)
public class RegistroContableSimulado implements RegistroContableService {

    @Override
    public void registrarDesembolso(DesembolsoContable desembolso) {
    }

    @Override
    public void registrarPago(PagoContable pago) {
    }

    @Override
    public void registrarSolucionSalud(SolucionSaludContable solucion) {
    }
}
