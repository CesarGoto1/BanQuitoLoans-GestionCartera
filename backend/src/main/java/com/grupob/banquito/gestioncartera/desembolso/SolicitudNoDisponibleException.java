package com.grupob.banquito.gestioncartera.desembolso;

public class SolicitudNoDisponibleException extends RuntimeException {

    public SolicitudNoDisponibleException(String mensaje) {
        super(mensaje);
    }
}
