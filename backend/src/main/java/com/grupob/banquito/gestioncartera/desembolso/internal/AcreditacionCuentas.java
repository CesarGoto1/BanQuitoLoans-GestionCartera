package com.grupob.banquito.gestioncartera.desembolso.internal;

public interface AcreditacionCuentas {

    String obtenerCuentaPrincipal(String cedulaCliente, String usuario);

    AcreditacionConfirmada acreditar(OrdenAcreditacion orden, String usuario);
}
