package com.grupob.banquito.gestioncartera.operacion;

public record CambioEstado(Integer idOperacion, EstadoCartera estadoAnterior, EstadoCartera estadoCartera) {
}
