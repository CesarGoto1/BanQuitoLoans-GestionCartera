package com.grupob.banquito.gestioncartera.desembolso.internal;

import com.grupob.banquito.gestioncartera.desembolso.IntegracionNoDisponibleException;
import com.grupob.banquito.gestioncartera.desembolso.SolicitudNoDisponibleException;
import com.grupob.banquito.gestioncartera.operacion.SistemaAmortizacion;
import com.grupob.banquito.originacion.grpc.OriginacionGrpcGrpc;
import com.grupob.banquito.originacion.grpc.PeticionObtenerSolicitudAprobada;
import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.grpc.client.GrpcChannelFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
@ConditionalOnProperty(name = "gestioncartera.integracion.originacion", havingValue = "grpc")
public class OriginacionGrpcClient implements ConsultaSolicitudAprobada {

    private static final long PLAZO_SEGUNDOS = 3;

    private final OriginacionGrpcGrpc.OriginacionGrpcBlockingStub stub;
    private final RestClient cuentas;

    public OriginacionGrpcClient(GrpcChannelFactory fabricaCanales, RestClient.Builder constructor,
            @Value("${gestioncartera.integracion.cuentas-url}") String urlCuentas) {
        this.stub = OriginacionGrpcGrpc.newBlockingStub(fabricaCanales.createChannel("originacion"));
        this.cuentas = constructor.clone().baseUrl(urlCuentas)
                .defaultHeader("X-Identificacion", "gestioncartera")
                .defaultHeader("X-Rol", "ANALISTA")
                .build();
    }

    @Override
    public SolicitudAprobada obtener(Integer idSolicitud) {
        com.grupob.banquito.originacion.grpc.SolicitudAprobada solicitud;
        try {
            solicitud = stub.withDeadlineAfter(PLAZO_SEGUNDOS, TimeUnit.SECONDS)
                    .obtenerSolicitudAprobada(PeticionObtenerSolicitudAprobada.newBuilder().setIdSolicitud(idSolicitud).build())
                    .getSolicitud();
        } catch (StatusRuntimeException excepcion) {
            Status.Code codigo = excepcion.getStatus().getCode();
            if (codigo == Status.Code.NOT_FOUND || codigo == Status.Code.FAILED_PRECONDITION) {
                throw new SolicitudNoDisponibleException("La solicitud " + idSolicitud + " no existe o no está aprobada.");
            }
            throw new IntegracionNoDisponibleException("No se pudo consultar la solicitud en Originación.");
        }
        return new SolicitudAprobada(solicitud.getIdSolicitud(), solicitud.getIdCliente(), solicitud.getCedulaCliente(),
                cuentaPrincipal(solicitud.getCedulaCliente()), new BigDecimal(solicitud.getMontoAprobado()), solicitud.getPlazoMeses(),
                new BigDecimal(solicitud.getTeaAsignada()), SistemaAmortizacion.valueOf(solicitud.getSistemaAmortizacion()),
                UUID.fromString(solicitud.getUuidDecision()),
                solicitud.getUuidDictamenRiesgo().isBlank() ? null : UUID.fromString(solicitud.getUuidDictamenRiesgo()));
    }

    private String cuentaPrincipal(String cedula) {
        List<CuentaPasivos> lista;
        try {
            lista = cuentas.get()
                    .uri("/api/analista/clientes/{cedula}/cuentas?soloActivas=true", cedula)
                    .retrieve()
                    .body(new ParameterizedTypeReference<List<CuentaPasivos>>() { });
        } catch (RestClientException excepcion) {
            throw new IntegracionNoDisponibleException("No se pudo consultar la cuenta del cliente en el Core de Pasivos.");
        }
        if (lista == null || lista.isEmpty()) {
            throw new SolicitudNoDisponibleException("El cliente " + cedula + " no tiene una cuenta activa en el Core de Pasivos.");
        }
        return lista.getFirst().numeroCuenta();
    }

    private record CuentaPasivos(String numeroCuenta, String tipoCuenta, String estadoCuenta) {
    }
}
