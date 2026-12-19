package com.grupob.banquito.gestioncartera.desembolso.internal;

import com.grupob.banquito.gestioncartera.desembolso.IntegracionNoDisponibleException;
import com.grupob.banquito.gestioncartera.desembolso.SolicitudNoDisponibleException;
import com.grupob.banquito.gestioncartera.operacion.SistemaAmortizacion;
import com.grupob.banquito.originacion.grpc.PeticionSolicitudAprobada;
import com.grupob.banquito.originacion.grpc.RespuestaSolicitudAprobada;
import com.grupob.banquito.originacion.grpc.SolicitudGrpcGrpc;
import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import java.math.BigDecimal;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.grpc.client.GrpcChannelFactory;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "gestioncartera.integracion.originacion", havingValue = "grpc")
public class OriginacionGrpcClient implements ConsultaSolicitudAprobada {

    private static final long PLAZO_SEGUNDOS = 3;

    private final SolicitudGrpcGrpc.SolicitudGrpcBlockingStub stub;

    public OriginacionGrpcClient(GrpcChannelFactory fabricaCanales) {
        this.stub = SolicitudGrpcGrpc.newBlockingStub(fabricaCanales.createChannel("originacion"));
    }

    @Override
    public SolicitudAprobada obtener(Integer idSolicitud) {
        try {
            RespuestaSolicitudAprobada respuesta = stub.withDeadlineAfter(PLAZO_SEGUNDOS, TimeUnit.SECONDS)
                    .obtenerSolicitudAprobada(PeticionSolicitudAprobada.newBuilder().setIdSolicitud(idSolicitud).build());
            return new SolicitudAprobada(respuesta.getIdSolicitud(), respuesta.getIdCliente(), respuesta.getCedulaCliente(),
                    respuesta.getCuentaDestino(), new BigDecimal(respuesta.getMontoAprobado()), respuesta.getPlazoMeses(),
                    new BigDecimal(respuesta.getTeaAsignada()), SistemaAmortizacion.valueOf(respuesta.getSistemaAmortizacion()),
                    UUID.fromString(respuesta.getUuidDecision()));
        } catch (StatusRuntimeException excepcion) {
            Status.Code codigo = excepcion.getStatus().getCode();
            if (codigo == Status.Code.NOT_FOUND || codigo == Status.Code.FAILED_PRECONDITION) {
                throw new SolicitudNoDisponibleException("La solicitud " + idSolicitud + " no existe o no está aprobada.");
            }
            throw new IntegracionNoDisponibleException("No se pudo consultar la solicitud en Originación.");
        }
    }
}
