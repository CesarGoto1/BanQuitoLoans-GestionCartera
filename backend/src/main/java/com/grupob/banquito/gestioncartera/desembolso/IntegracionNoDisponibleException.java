package com.grupob.banquito.gestioncartera.desembolso;

public class IntegracionNoDisponibleException extends RuntimeException {

    public IntegracionNoDisponibleException(String mensaje) {
        super(mensaje);
    }
}
