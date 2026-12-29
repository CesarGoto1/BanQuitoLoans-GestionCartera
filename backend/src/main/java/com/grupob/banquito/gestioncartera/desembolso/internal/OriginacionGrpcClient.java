package com.grupob.banquito.gestioncartera.desembolso.internal;

import com.grupob.banquito.gestioncartera.desembolso.IntegracionNoDisponibleException;
import com.grupob.banquito.gestioncartera.desembolso.SolicitudNoDisponibleException;
import com.grupob.banquito.gestioncartera.operacion.SistemaAmortizacion;
import com.grupob.banquito.originacion.grpc.OriginacionGrpcGrpc;
import com.grupob.banquito.originacion.grpc.PeticionObtenerSolicitudAprobada;
import com.grupob.banquito.originacion.grpc.PeticionRegistrarDesembolso;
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
public class OriginacionGrpcClient implements ConsultaSolicitudAprobada, AvisoDesembolsoOriginacion {

    private static final long PLAZO_SEGUNDOS = 3;

    private final OriginacionGrpcGrpc.OriginacionGrpcBlockingStub stub;

    public OriginacionGrpcClient(GrpcChannelFactory fabricaCanales) {
        this.stub = OriginacionGrpcGrpc.newBlockingStub(fabricaCanales.createChannel("originacion"));
    }

    @Override
    public SolicitudAprobada obtener(Integer idSolicitud) {
        try {
            com.grupob.banquito.originacion.grpc.SolicitudAprobada solicitud = stub.withDeadlineAfter(PLAZO_SEGUNDOS, TimeUnit.SECONDS)
                    .obtenerSolicitudAprobada(PeticionObtenerSolicitudAprobada.newBuilder().setIdSolicitud(idSolicitud).build())
                    .getSolicitud();
            if (solicitud.getUuidDecision().isBlank() || solicitud.getUuidDictamenRiesgo().isBlank()) {
                throw new SolicitudNoDisponibleException("La solicitud " + idSolicitud + " no tiene una decisión de aprobación registrada.");
            }
            return new SolicitudAprobada(solicitud.getIdSolicitud(),
                    solicitud.getIdCliente(), solicitud.getCedulaCliente(), new BigDecimal(solicitud.getMontoAprobado()),
                    solicitud.getPlazoMeses(), new BigDecimal(solicitud.getTeaAsignada()),
                    SistemaAmortizacion.valueOf(solicitud.getSistemaAmortizacion()), UUID.fromString(solicitud.getUuidDecision()),
                    UUID.fromString(solicitud.getUuidDictamenRiesgo()));
        } catch (StatusRuntimeException excepcion) {
            Status.Code codigo = excepcion.getStatus().getCode();
            if (codigo == Status.Code.NOT_FOUND || codigo == Status.Code.FAILED_PRECONDITION) {
                throw new SolicitudNoDisponibleException("La solicitud " + idSolicitud + " no existe o no está aprobada.");
            }
            throw new IntegracionNoDisponibleException("No se pudo consultar la solicitud en Originación.");
        }
    }

    @Override
    public void registrarDesembolso(Integer idSolicitud, String numeroOperacion, String usuario) {
        try {
            stub.withDeadlineAfter(PLAZO_SEGUNDOS, TimeUnit.SECONDS)
                    .registrarDesembolso(PeticionRegistrarDesembolso.newBuilder()
                            .setIdSolicitud(idSolicitud)
                            .setNumeroOperacion(numeroOperacion)
                            .setUsuario(usuario == null ? "" : usuario)
                            .build());
        } catch (StatusRuntimeException excepcion) {
            throw new IntegracionNoDisponibleException("No se pudo avisar a Originación del desembolso de la solicitud "
                    + idSolicitud + ".");
        }
    }
}
