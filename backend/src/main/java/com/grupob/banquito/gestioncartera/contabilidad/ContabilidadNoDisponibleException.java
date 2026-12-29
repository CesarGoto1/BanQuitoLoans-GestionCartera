package com.grupob.banquito.gestioncartera.contabilidad;

public class ContabilidadNoDisponibleException extends RuntimeException {

    public ContabilidadNoDisponibleException(String mensaje) {
        super(mensaje);
    }
}
