package com.grupob.banquito.gestioncartera.contabilidad;

public interface RegistroContableService {

    void registrarDesembolso(DesembolsoContable desembolso);

    void registrarPago(PagoContable pago);

    void registrarSolucionSalud(SolucionSaludContable solucion);
}
