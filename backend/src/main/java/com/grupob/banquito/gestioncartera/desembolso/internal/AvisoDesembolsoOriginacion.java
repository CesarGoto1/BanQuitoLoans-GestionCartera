package com.grupob.banquito.gestioncartera.desembolso.internal;

public interface AvisoDesembolsoOriginacion {

    void registrarDesembolso(Integer idSolicitud, String numeroOperacion, String usuario);
}
