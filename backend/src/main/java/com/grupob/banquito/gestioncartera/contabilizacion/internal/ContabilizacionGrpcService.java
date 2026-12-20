package com.grupob.banquito.gestioncartera.contabilizacion.internal;

import com.grupob.banquito.contabilidadeod.grpc.ContabilidadEodGrpcGrpc;
import com.grupob.banquito.contabilidadeod.grpc.PeticionRegistrarDesembolso;
import com.grupob.banquito.contabilidadeod.grpc.PeticionRegistrarPago;
import com.grupob.banquito.gestioncartera.contabilizacion.ContabilizacionNoDisponibleException;
import com.grupob.banquito.gestioncartera.contabilizacion.ContabilizacionService;
import com.grupob.banquito.gestioncartera.contabilizacion.ResultadoContabilizacion;
import io.grpc.StatusRuntimeException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.TimeUnit;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.grpc.client.GrpcChannelFactory;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;

@Service
@ConditionalOnProperty(name = "gestioncartera.integracion.contabilidadeod", havingValue = "grpc")
class ContabilizacionGrpcService implements ContabilizacionService {

    private static final long PLAZO_SEGUNDOS = 5;
    private static final int BASE_SOLICITUD_REFINANCIAMIENTO = 900_000_000;

    private final ContabilidadEodGrpcGrpc.ContabilidadEodGrpcBlockingStub stub;
    private final JdbcClient jdbc;

    ContabilizacionGrpcService(GrpcChannelFactory fabricaCanales, JdbcClient jdbc) {
        this.stub = ContabilidadEodGrpcGrpc.newBlockingStub(fabricaCanales.createChannel("contabilidadeod"));
        this.jdbc = jdbc;
    }

    private record Desembolso(int idOperacion, String numeroOperacion, BigDecimal montoAprobado, BigDecimal montoNeto,
            BigDecimal contribucionSolca) {
    }

    private record PagoDia(int idPago, int idOperacion, String numeroOperacion, String claveIdempotencia, String estadoCartera,
            boolean esRecuperacion, BigDecimal capital, BigDecimal interes, BigDecimal mora, BigDecimal seguro) {
    }

    @Override
    public ResultadoContabilizacion contabilizarDia(LocalDate fecha) {
        List<Desembolso> desembolsos = jdbc.sql("""
                        SELECT "idOperacion", "numeroOperacion", "montoAprobado", "montoNeto", "contribucionSolca"
                        FROM "originacionCartera"."operaciones"
                        WHERE "fechaDesembolso" = :fecha AND "idSolicitud" < :baseRefinanciamiento
                        ORDER BY "idOperacion"
                        """)
                .param("fecha", fecha)
                .param("baseRefinanciamiento", BASE_SOLICITUD_REFINANCIAMIENTO)
                .query(Desembolso.class)
                .list();
        List<PagoDia> pagos = jdbc.sql("""
                        SELECT p."idPago", p."idOperacion", o."numeroOperacion", p."claveIdempotencia", o."estadoCartera",
                               p."esRecuperacion",
                               COALESCE(SUM(d."aplicadoCapital" + d."anticipado"), 0) AS capital,
                               COALESCE(SUM(d."aplicadoInteres"), 0) AS interes,
                               COALESCE(SUM(d."aplicadoMora"), 0) AS mora,
                               COALESCE(SUM(d."aplicadoSeguro"), 0) AS seguro
                        FROM "originacionCartera"."pagos" p
                        JOIN "originacionCartera"."operaciones" o ON o."idOperacion" = p."idOperacion"
                        LEFT JOIN "originacionCartera"."detallesPago" d ON d."idPago" = p."idPago"
                        WHERE p."fechaPago" = :fecha AND p."montoAplicado" > 0
                        GROUP BY p."idPago", p."idOperacion", o."numeroOperacion", p."claveIdempotencia", o."estadoCartera",
                                 p."esRecuperacion"
                        ORDER BY p."idPago"
                        """)
                .param("fecha", fecha)
                .query(PagoDia.class)
                .list();
        try {
            for (Desembolso d : desembolsos) {
                llamar().registrarDesembolso(PeticionRegistrarDesembolso.newBuilder()
                        .setIdOperacion(d.idOperacion())
                        .setNumeroOperacion(d.numeroOperacion())
                        .setFecha(fecha.toString())
                        .setMontoAprobado(d.montoAprobado().toPlainString())
                        .setMontoNeto(d.montoNeto().toPlainString())
                        .setContribucionSolca(d.contribucionSolca().toPlainString())
                        .build());
            }
            int pagosEnviados = 0;
            for (PagoDia p : pagos) {
                if (p.capital().add(p.interes()).add(p.mora()).add(p.seguro()).signum() <= 0) {
                    continue;
                }
                llamar().registrarPago(PeticionRegistrarPago.newBuilder()
                        .setClavePago(p.claveIdempotencia())
                        .setIdOperacion(p.idOperacion())
                        .setNumeroOperacion(p.numeroOperacion())
                        .setFecha(fecha.toString())
                        .setEstadoCartera(p.estadoCartera())
                        .setCapital(p.capital().toPlainString())
                        .setInteres(p.interes().toPlainString())
                        .setMora(p.mora().toPlainString())
                        .setSeguro(p.seguro().toPlainString())
                        .setEsRecuperacion(p.esRecuperacion())
                        .build());
                pagosEnviados++;
            }
            return new ResultadoContabilizacion(desembolsos.size(), pagosEnviados);
        } catch (StatusRuntimeException excepcion) {
            throw new ContabilizacionNoDisponibleException(
                    "Contabilidad y EOD no registró los asientos del día: " + excepcion.getStatus().getDescription(), excepcion);
        }
    }

    private ContabilidadEodGrpcGrpc.ContabilidadEodGrpcBlockingStub llamar() {
        return stub.withDeadlineAfter(PLAZO_SEGUNDOS, TimeUnit.SECONDS);
    }
}
