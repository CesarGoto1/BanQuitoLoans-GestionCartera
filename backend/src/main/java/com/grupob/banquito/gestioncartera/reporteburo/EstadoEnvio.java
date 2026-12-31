package com.grupob.banquito.gestioncartera.reporteburo;

public enum EstadoEnvio {
    NO_ENVIADA,
    RECIBIDA,
    EN_PROCESO,
    PROCESADA,
    PROCESADA_CON_ERRORES,
    FALLIDA;

    public boolean enCurso() {
        return this == RECIBIDA || this == EN_PROCESO;
    }
}
