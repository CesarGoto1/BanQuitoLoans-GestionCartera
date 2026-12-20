package com.grupob.banquito.gestioncartera.operacion.internal;

import com.grupob.banquito.gestioncartera.operacion.OperacionNueva;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

@Component
class RegistroAutorizacion {

    private final JdbcClient jdbc;

    RegistroAutorizacion(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    void registrar(OperacionNueva nueva, String usuario) {
        jdbc.sql("""
                        INSERT INTO "originacionCartera"."autorizacionesRecibidas"
                            ("uuidDecision", "uuidDictamenRiesgo", "idSolicitud", "versionSolicitud", "idCliente", "cedulaCliente",
                             "monto", "plazoMeses", "sistemaAmortizacion", "tea", "resultado", "verificadoEn", "usuarioCreacion")
                        VALUES (:decision, :dictamen, :solicitud, 0, :cliente, :cedula, :monto, :plazo, :sistema, :tea, 'APROBADA',
                                CURRENT_TIMESTAMP, :usuario)
                        ON CONFLICT ("uuidDecision") DO NOTHING
                        """)
                .param("decision", nueva.uuidDecision())
                .param("dictamen", nueva.uuidDictamenRiesgo() == null ? nueva.uuidDecision() : nueva.uuidDictamenRiesgo())
                .param("solicitud", nueva.idSolicitud())
                .param("cliente", nueva.idCliente())
                .param("cedula", nueva.cedulaCliente())
                .param("monto", nueva.montoAprobado())
                .param("plazo", nueva.plazoMeses())
                .param("sistema", nueva.sistemaAmortizacion().name())
                .param("tea", nueva.teaAsignada())
                .param("usuario", usuario)
                .update();
    }
}
