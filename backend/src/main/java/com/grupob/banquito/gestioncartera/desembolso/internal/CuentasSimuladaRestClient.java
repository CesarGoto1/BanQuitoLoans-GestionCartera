package com.grupob.banquito.gestioncartera.desembolso.internal;

import java.nio.charset.StandardCharsets;
import java.util.UUID;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "gestioncartera.integracion.cuentas", havingValue = "simulada", matchIfMissing = true)
public class CuentasSimuladaRestClient implements AcreditacionCuentas {

    private static final String PREFIJO_CUENTA_SIMULADA = "22";

    @Override
    public String obtenerCuentaPrincipal(String cedulaCliente, String usuario) {
        return PREFIJO_CUENTA_SIMULADA + cedulaCliente;
    }

    @Override
    public AcreditacionConfirmada acreditar(OrdenAcreditacion orden, String usuario) {
        UUID transaccion = UUID.nameUUIDFromBytes(orden.claveIdempotencia().getBytes(StandardCharsets.UTF_8));
        return new AcreditacionConfirmada(transaccion, "SIM-" + orden.numeroOperacion());
    }
}
