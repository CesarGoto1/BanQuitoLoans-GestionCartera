package com.grupob.banquito.gestioncartera.contabilidad.internal;

import com.grupob.banquito.contabilidadeod.grpc.ContabilidadEodGrpcGrpc;
import com.grupob.banquito.contabilidadeod.grpc.PeticionRegistrarDesembolso;
import com.grupob.banquito.contabilidadeod.grpc.PeticionRegistrarPago;
import com.grupob.banquito.contabilidadeod.grpc.PeticionRegistrarSolucionSalud;
import com.grupob.banquito.gestioncartera.contabilidad.ContabilidadNoDisponibleException;
import com.grupob.banquito.gestioncartera.contabilidad.DesembolsoContable;
import com.grupob.banquito.gestioncartera.contabilidad.PagoContable;
import com.grupob.banquito.gestioncartera.contabilidad.RegistroContableService;
import com.grupob.banquito.gestioncartera.contabilidad.SolucionSaludContable;
import io.grpc.Metadata;
import io.grpc.StatusRuntimeException;
import io.grpc.stub.MetadataUtils;
import java.math.BigDecimal;
import java.util.concurrent.TimeUnit;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.grpc.client.GrpcChannelFactory;
import org.springframework.stereotype.Service;

@Service
@ConditionalOnProperty(name = "gestioncartera.integracion.contabilidadeod", havingValue = "grpc")
public class RegistroContableGrpcClient implements RegistroContableService {

    private static final long PLAZO_SEGUNDOS = 3;
    private static final Metadata.Key<String> CABECERA_IDENTIFICACION =
            Metadata.Key.of("x-identificacion", Metadata.ASCII_STRING_MARSHALLER);

    private final ContabilidadEodGrpcGrpc.ContabilidadEodGrpcBlockingStub stub;

    public RegistroContableGrpcClient(GrpcChannelFactory fabricaCanales) {
        this.stub = ContabilidadEodGrpcGrpc.newBlockingStub(fabricaCanales.createChannel("contabilidadeod"));
    }

    @Override
    public void registrarDesembolso(DesembolsoContable desembolso) {
        try {
            conUsuario(desembolso.usuario()).registrarDesembolso(PeticionRegistrarDesembolso.newBuilder()
                    .setIdOperacion(desembolso.idOperacion())
                    .setNumeroOperacion(desembolso.numeroOperacion())
                    .setFecha(desembolso.fecha().toString())
                    .setMontoAprobado(desembolso.montoAprobado().toPlainString())
                    .setMontoNeto(desembolso.montoNeto().toPlainString())
                    .setContribucionSolca(desembolso.contribucionSolca().toPlainString())
                    .build());
        } catch (StatusRuntimeException excepcion) {
            throw new ContabilidadNoDisponibleException("No se pudo registrar el asiento del desembolso de la operación "
                    + desembolso.numeroOperacion() + " en Contabilidad: " + excepcion.getStatus().getDescription());
        }
    }

    @Override
    public void registrarPago(PagoContable pago) {
        try {
            conUsuario(pago.usuario()).registrarPago(PeticionRegistrarPago.newBuilder()
                    .setClavePago(pago.clavePago())
                    .setIdOperacion(pago.idOperacion())
                    .setNumeroOperacion(pago.numeroOperacion())
                    .setFecha(pago.fecha().toString())
                    .setEstadoCartera(pago.estadoCartera())
                    .setCapital(texto(pago.capital()))
                    .setInteres(texto(pago.interes()))
                    .setMora(texto(pago.mora()))
                    .setSeguro(texto(pago.seguro()))
                    .setEsRecuperacion(pago.esRecuperacion())
                    .build());
        } catch (StatusRuntimeException excepcion) {
            throw new ContabilidadNoDisponibleException("No se pudo registrar el asiento del pago de la operación "
                    + pago.numeroOperacion() + " en Contabilidad: " + excepcion.getStatus().getDescription());
        }
    }

    @Override
    public void registrarSolucionSalud(SolucionSaludContable solucion) {
        try {
            conUsuario(solucion.usuario()).registrarSolucionSalud(PeticionRegistrarSolucionSalud.newBuilder()
                    .setClave(solucion.clave())
                    .setIdOperacion(solucion.idOperacion())
                    .setNumeroOperacion(solucion.numeroOperacion())
                    .setFecha(solucion.fecha().toString())
                    .setDescripcion(solucion.descripcion())
                    .setEstadoAnterior(solucion.estadoAnterior())
                    .setCapitalAnterior(texto(solucion.capitalAnterior()))
                    .setInteres(texto(solucion.interes()))
                    .setMora(texto(solucion.mora()))
                    .setSeguro(texto(solucion.seguro()))
                    .build());
        } catch (StatusRuntimeException excepcion) {
            throw new ContabilidadNoDisponibleException("No se pudo registrar el asiento de la solución de salud de la operación "
                    + solucion.numeroOperacion() + " en Contabilidad: " + excepcion.getStatus().getDescription());
        }
    }

    private ContabilidadEodGrpcGrpc.ContabilidadEodGrpcBlockingStub conUsuario(String usuario) {
        Metadata cabeceras = new Metadata();
        if (usuario != null && !usuario.isBlank()) {
            cabeceras.put(CABECERA_IDENTIFICACION, usuario);
        }
        return stub.withInterceptors(MetadataUtils.newAttachHeadersInterceptor(cabeceras))
                .withDeadlineAfter(PLAZO_SEGUNDOS, TimeUnit.SECONDS);
    }

    private String texto(BigDecimal valor) {
        return valor == null ? "0.00" : valor.toPlainString();
    }
}
