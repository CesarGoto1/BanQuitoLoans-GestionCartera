package com.grupob.banquito.gestioncartera.pago.internal;

public interface CancelacionService {

    RespuestaLiquidacion consultar(String numeroOperacion);

    RespuestaCancelacion cancelar(String numeroOperacion, PeticionCancelarOperacion peticion, String usuario);
}
