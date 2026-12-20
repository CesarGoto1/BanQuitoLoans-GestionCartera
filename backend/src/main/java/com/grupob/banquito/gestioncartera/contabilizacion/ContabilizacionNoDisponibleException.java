package com.grupob.banquito.gestioncartera.contabilizacion;

public class ContabilizacionNoDisponibleException extends RuntimeException {

    public ContabilizacionNoDisponibleException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
