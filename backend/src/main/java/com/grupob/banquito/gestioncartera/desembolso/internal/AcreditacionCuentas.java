package com.grupob.banquito.gestioncartera.desembolso.internal;

public interface AcreditacionCuentas {

    AcreditacionConfirmada acreditar(OrdenAcreditacion orden);
}
