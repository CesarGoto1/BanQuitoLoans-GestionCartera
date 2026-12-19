package com.grupob.banquito.gestioncartera.fechanegocio;

public class FechaNegocioNoDisponibleException extends RuntimeException {

    public FechaNegocioNoDisponibleException(String mensaje) {
        super(mensaje);
    }
}
