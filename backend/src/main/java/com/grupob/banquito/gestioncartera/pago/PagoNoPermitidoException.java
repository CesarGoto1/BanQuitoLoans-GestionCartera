package com.grupob.banquito.gestioncartera.pago;

public class PagoNoPermitidoException extends RuntimeException {

    public PagoNoPermitidoException(String mensaje) {
        super(mensaje);
    }
}
