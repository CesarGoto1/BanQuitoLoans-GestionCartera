package com.grupob.banquito.gestioncartera.parametro.internal;

import com.grupob.banquito.gestioncartera.parametro.CodigoParametro;
import com.grupob.banquito.gestioncartera.parametro.ParametroNoDisponibleException;
import com.grupob.banquito.gestioncartera.parametro.ParametroService;
import com.grupob.banquito.parametrizacion.grpc.ParametrizacionGrpcGrpc;
import com.grupob.banquito.parametrizacion.grpc.PeticionObtenerValorParametro;
import com.grupob.banquito.parametrizacion.grpc.RespuestaObtenerValorParametro;
import io.grpc.StatusRuntimeException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.concurrent.TimeUnit;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.grpc.client.GrpcChannelFactory;
import org.springframework.stereotype.Service;

@Service
@ConditionalOnProperty(name = "gestioncartera.integracion.parametrizacion", havingValue = "grpc", matchIfMissing = true)
public class ParametrizacionGrpcClient implements ParametroService {

    private static final long PLAZO_SEGUNDOS = 3;

    private final ParametrizacionGrpcGrpc.ParametrizacionGrpcBlockingStub stub;

    public ParametrizacionGrpcClient(GrpcChannelFactory fabricaCanales) {
        this.stub = ParametrizacionGrpcGrpc.newBlockingStub(fabricaCanales.createChannel("parametrizacion"));
    }

    @Override
    public BigDecimal obtenerValor(CodigoParametro codigoParametro, LocalDate fecha) {
        try {
            RespuestaObtenerValorParametro respuesta = stub.withDeadlineAfter(PLAZO_SEGUNDOS, TimeUnit.SECONDS)
                    .obtenerValorParametro(PeticionObtenerValorParametro.newBuilder()
                            .setCodigo(codigoParametro.getCodigo())
                            .setFecha(fecha.toString())
                            .build());
            return new BigDecimal(respuesta.getValorParametro().getValorNumerico());
        } catch (StatusRuntimeException | NumberFormatException excepcion) {
            throw new ParametroNoDisponibleException("No se pudo obtener el parámetro " + codigoParametro.getCodigo()
                    + " desde Parametrización.");
        }
    }
}
