package com.grupob.banquito.gestioncartera.pago.internal;

public interface AbonoService {

    RespuestaAbono registrar(String numeroOperacion, PeticionRegistrarAbono peticion, String usuario);
}
