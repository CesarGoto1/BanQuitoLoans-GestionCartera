package com.grupob.banquito.gestioncartera.parametro;

public enum CodigoParametro {
    FACTOR_SEGURO("PAR-07"),
    CONTRIBUCION_SOLCA("PAR-08"),
    BASE_DIAS("PAR-11"),
    ABONO_MINIMO("PAR-12");

    private final String codigo;

    CodigoParametro(String codigo) {
        this.codigo = codigo;
    }

    public String getCodigo() {
        return codigo;
    }
}
