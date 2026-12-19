package com.grupob.banquito.gestioncartera.desembolso.internal;

import java.nio.charset.StandardCharsets;
import java.util.UUID;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "gestioncartera.integracion.cuentas", havingValue = "simulada", matchIfMissing = true)
public class CuentasSimuladaRestClient implements AcreditacionCuentas {

    @Override
    public AcreditacionConfirmada acreditar(OrdenAcreditacion orden) {
        UUID transaccion = UUID.nameUUIDFromBytes(orden.claveIdempotencia().getBytes(StandardCharsets.UTF_8));
        return new AcreditacionConfirmada(transaccion, "SIM-" + orden.numeroOperacion());
    }
}
