package com.grupob.banquito.gestioncartera.desembolso;

public interface DesembolsoService {

    ResultadoDesembolso desembolsar(Integer idSolicitud, String usuario);
}
