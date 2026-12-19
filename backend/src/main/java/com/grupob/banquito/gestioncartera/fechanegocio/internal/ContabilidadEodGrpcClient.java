package com.grupob.banquito.gestioncartera.fechanegocio.internal;

import com.grupob.banquito.contabilidadeod.grpc.ContabilidadEodGrpcGrpc;
import com.grupob.banquito.contabilidadeod.grpc.PeticionObtenerFechaNegocio;
import com.grupob.banquito.gestioncartera.fechanegocio.FechaNegocioNoDisponibleException;
import com.grupob.banquito.gestioncartera.fechanegocio.FechaNegocioService;
import io.grpc.StatusRuntimeException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.concurrent.TimeUnit;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.grpc.client.GrpcChannelFactory;
import org.springframework.stereotype.Service;

@Service
@ConditionalOnProperty(name = "gestioncartera.integracion.contabilidadeod", havingValue = "grpc")
public class ContabilidadEodGrpcClient implements FechaNegocioService {

    private static final long PLAZO_SEGUNDOS = 3;

    private final ContabilidadEodGrpcGrpc.ContabilidadEodGrpcBlockingStub stub;

    public ContabilidadEodGrpcClient(GrpcChannelFactory fabricaCanales) {
        this.stub = ContabilidadEodGrpcGrpc.newBlockingStub(fabricaCanales.createChannel("contabilidadeod"));
    }

    @Override
    public LocalDate obtenerFechaActual() {
        try {
            return LocalDate.parse(stub.withDeadlineAfter(PLAZO_SEGUNDOS, TimeUnit.SECONDS)
                    .obtenerFechaNegocio(PeticionObtenerFechaNegocio.getDefaultInstance())
                    .getFechaNegocio());
        } catch (StatusRuntimeException | DateTimeParseException excepcion) {
            throw new FechaNegocioNoDisponibleException("No se pudo obtener la fecha de negocio desde Contabilidad y EOD.");
        }
    }
}
