package com.grupob.banquito.gestioncartera.operacion;

public class OperacionNoEncontradaException extends RuntimeException {

    public OperacionNoEncontradaException(String mensaje) {
        super(mensaje);
    }
}
