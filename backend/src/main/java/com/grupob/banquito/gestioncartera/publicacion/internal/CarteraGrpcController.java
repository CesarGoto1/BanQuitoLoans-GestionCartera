package com.grupob.banquito.gestioncartera.publicacion.internal;

import com.grupob.banquito.gestioncartera.fechanegocio.FechaNegocioNoDisponibleException;
import com.grupob.banquito.parametrizacion.grpc.PeticionListarTramosCartera;
import com.grupob.banquito.parametrizacion.grpc.ParametrizacionGrpcGrpc;
import com.grupob.banquito.parametrizacion.grpc.TramoCartera;
import com.grupob.banquito.cartera.grpc.CarteraGrpcGrpc;
import com.grupob.banquito.cartera.grpc.CuotaExigible;
import com.grupob.banquito.cartera.grpc.OperacionFotografia;
import com.grupob.banquito.cartera.grpc.PeticionAplicarCobro;
import com.grupob.banquito.cartera.grpc.PeticionConsultarMoraCliente;
import com.grupob.banquito.cartera.grpc.PeticionFotografiaCartera;
import com.grupob.banquito.cartera.grpc.PeticionListarCuotasExigibles;
import com.grupob.banquito.cartera.grpc.RespuestaAplicarCobro;
import com.grupob.banquito.cartera.grpc.RespuestaConsultarMoraCliente;
import com.grupob.banquito.cartera.grpc.RespuestaFotografiaCartera;
import com.grupob.banquito.cartera.grpc.RespuestaListarCuotasExigibles;
import com.grupob.banquito.gestioncartera.operacion.CuotaPorCobrar;
import com.grupob.banquito.gestioncartera.operacion.DatosOperacion;
import com.grupob.banquito.gestioncartera.operacion.EstadoCartera;
import com.grupob.banquito.gestioncartera.operacion.OperacionNoEncontradaException;
import com.grupob.banquito.gestioncartera.operacion.OperacionNoPermitidaException;
import com.grupob.banquito.gestioncartera.operacion.OperacionService;
import com.grupob.banquito.gestioncartera.pago.DetalleAplicado;
import com.grupob.banquito.gestioncartera.pago.OrigenPago;
import com.grupob.banquito.gestioncartera.pago.PagoNoPermitidoException;
import com.grupob.banquito.gestioncartera.pago.PagoRecibido;
import com.grupob.banquito.gestioncartera.pago.PagoService;
import com.grupob.banquito.gestioncartera.pago.ResultadoPago;
import com.grupob.banquito.gestioncartera.parametro.ParametroNoDisponibleException;
import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import io.grpc.stub.StreamObserver;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.function.Supplier;
import org.springframework.data.domain.Pageable;
import org.springframework.grpc.client.GrpcChannelFactory;
import org.springframework.grpc.server.service.GrpcService;

@GrpcService
public class CarteraGrpcController extends CarteraGrpcGrpc.CarteraGrpcImplBase {

    private static final long PLAZO_PARAMETRIZACION_SEGUNDOS = 5;

    private final OperacionService operacionService;
    private final PagoService pagoService;
    private final ParametrizacionGrpcGrpc.ParametrizacionGrpcBlockingStub parametrizacion;

    public CarteraGrpcController(OperacionService operacionService, PagoService pagoService, GrpcChannelFactory fabricaCanales) {
        this.operacionService = operacionService;
        this.pagoService = pagoService;
        this.parametrizacion = ParametrizacionGrpcGrpc.newBlockingStub(fabricaCanales.createChannel("parametrizacion"));
    }

    @Override
    public void consultarMoraCliente(PeticionConsultarMoraCliente peticion, StreamObserver<RespuestaConsultarMoraCliente> observador) {
        responder(observador, () -> {
            int diasMoraMaximo = operacionService.buscar(peticion.getCedulaCliente(), null, Pageable.unpaged()).stream()
                    .filter(operacion -> operacion.estadoCartera() != EstadoCartera.CANCELADA)
                    .mapToInt(operacion -> operacion.diasMora() == null ? 0 : operacion.diasMora())
                    .max()
                    .orElse(0);
            return RespuestaConsultarMoraCliente.newBuilder()
                    .setTieneMora(diasMoraMaximo > 0)
                    .setDiasMoraMaximo(diasMoraMaximo)
                    .build();
        });
    }

    @Override
    public void listarCuotasExigibles(PeticionListarCuotasExigibles peticion, StreamObserver<RespuestaListarCuotasExigibles> observador) {
        responder(observador, () -> {
            Map<String, CuotaExigible.Builder> porOperacion = new LinkedHashMap<>();
            for (CuotaPorCobrar cuota : operacionService.listarCuotasPorCobrar(LocalDate.parse(peticion.getFechaNegocio()))) {
                CuotaExigible.Builder acumulada = porOperacion.computeIfAbsent(cuota.numeroOperacion(), numero -> CuotaExigible.newBuilder()
                        .setNumeroOperacion(numero)
                        .setCedulaCliente(cuota.cedulaCliente())
                        .setCuentaPrincipal(cuota.cuentaDestino())
                        .setMontoExigible("0"));
                acumulada.setMontoExigible(new BigDecimal(acumulada.getMontoExigible()).add(cuota.valorPendiente()).toPlainString());
            }
            return RespuestaListarCuotasExigibles.newBuilder()
                    .addAllCuotas(porOperacion.values().stream().map(CuotaExigible.Builder::build).toList())
                    .build();
        });
    }

    @Override
    public void aplicarCobro(PeticionAplicarCobro peticion, StreamObserver<RespuestaAplicarCobro> observador) {
        responder(observador, () -> {
            DatosOperacion operacion = operacionService.obtenerPorNumero(peticion.getNumeroOperacion());
            ResultadoPago resultado;
            try {
                resultado = pagoService.aplicarPago(new PagoRecibido(leerUuid(peticion.getUuidTransaccion()), operacion.idOperacion(),
                        new BigDecimal(peticion.getMonto()), origen(peticion.getCanal()), LocalDate.parse(peticion.getFechaNegocio()),
                        usuario()));
            } catch (PagoNoPermitidoException excepcion) {
                return RespuestaAplicarCobro.newBuilder()
                        .setAplicado(false)
                        .setCodigoRechazo("PAGO_NO_PERMITIDO")
                        .build();
            }
            return RespuestaAplicarCobro.newBuilder()
                    .setAplicado(true)
                    .setAplicadoSeguro(sumar(resultado.detalles(), DetalleAplicado::aplicadoSeguro))
                    .setAplicadoMora(sumar(resultado.detalles(), DetalleAplicado::aplicadoMora))
                    .setAplicadoInteres(sumar(resultado.detalles(), DetalleAplicado::aplicadoInteres))
                    .setAplicadoCapital(sumar(resultado.detalles(), DetalleAplicado::aplicadoCapital))
                    .setAplicadoAnticipado(sumar(resultado.detalles(), DetalleAplicado::anticipado))
                    .setExcedenteDevolver(resultado.excedenteDevuelto().toPlainString())
                    .build();
        });
    }

    @Override
    public void consultarFotografiaCartera(PeticionFotografiaCartera peticion, StreamObserver<RespuestaFotografiaCartera> observador) {
        responder(observador, () -> {
            LocalDate fechaCorte = LocalDate.parse(peticion.getFechaCorte());
            List<TramoCartera> tramos = listarTramos(fechaCorte);
            List<OperacionFotografia> operaciones = operacionService.buscar(null, null, Pageable.unpaged()).stream()
                    .filter(operacion -> operacion.estadoCartera() != EstadoCartera.CANCELADA)
                    .map(operacion -> fotografia(operacion, tramos))
                    .toList();
            return RespuestaFotografiaCartera.newBuilder()
                    .setConfirmada(true)
                    .addAllOperaciones(operaciones)
                    .build();
        });
    }

    private OperacionFotografia fotografia(DatosOperacion operacion, List<TramoCartera> tramos) {
        int diasMora = operacion.diasMora() == null ? 0 : operacion.diasMora();
        TramoCartera tramo = tramos.stream()
                .filter(candidato -> diasMora >= candidato.getDiasDesde()
                        && (!candidato.hasDiasHasta() || diasMora <= candidato.getDiasHasta()))
                .findFirst()
                .orElse(null);
        BigDecimal porcentaje = tramo == null || tramo.getPorcentajeProvision().isBlank()
                ? BigDecimal.ZERO : new BigDecimal(tramo.getPorcentajeProvision());
        return OperacionFotografia.newBuilder()
                .setIdOperacion(operacion.idOperacion())
                .setIdCliente(operacion.idCliente())
                .setCodigoTramo(tramo == null ? "" : tramo.getCodigo())
                .setEstadoCartera(operacion.estadoCartera().name())
                .setDiasMora(diasMora)
                .setSaldoCapital(operacion.saldoCapital().toPlainString())
                .setValorProvision(operacion.saldoCapital().multiply(porcentaje).setScale(2, RoundingMode.HALF_UP).toPlainString())
                .setMontoOriginal(operacion.montoAprobado().toPlainString())
                .setPlazoMeses(operacion.plazoMeses())
                .setSistemaAmortizacion(operacion.sistemaAmortizacion().name())
                .build();
    }

    private List<TramoCartera> listarTramos(LocalDate fecha) {
        try {
            return parametrizacion.withDeadlineAfter(PLAZO_PARAMETRIZACION_SEGUNDOS, TimeUnit.SECONDS)
                    .listarTramosCartera(PeticionListarTramosCartera.newBuilder().setFecha(fecha.toString()).build())
                    .getTramosCarteraList();
        } catch (StatusRuntimeException excepcion) {
            throw new ParametroNoDisponibleException("No se pudieron obtener los tramos de cartera desde Parametrización.");
        }
    }

    private OrigenPago origen(String canal) {
        return canal != null && canal.toUpperCase().contains("DEBITO") ? OrigenPago.DEBITO_AUTOMATICO : OrigenPago.RECAUDACION_BATCH;
    }

    private UUID leerUuid(String valor) {
        try {
            return UUID.fromString(valor);
        } catch (IllegalArgumentException excepcion) {
            return UUID.nameUUIDFromBytes(valor.getBytes(StandardCharsets.UTF_8));
        }
    }

    private String sumar(List<DetalleAplicado> detalles, Function<DetalleAplicado, BigDecimal> campo) {
        return detalles.stream().map(campo).reduce(BigDecimal.ZERO, BigDecimal::add).toPlainString();
    }

    private <R> void responder(StreamObserver<R> observador, Supplier<R> accion) {
        R respuesta;
        try {
            respuesta = accion.get();
        } catch (OperacionNoEncontradaException excepcion) {
            observador.onError(error(Status.NOT_FOUND, excepcion.getMessage()));
            return;
        } catch (OperacionNoPermitidaException excepcion) {
            observador.onError(error(Status.FAILED_PRECONDITION, excepcion.getMessage()));
            return;
        } catch (ParametroNoDisponibleException | FechaNegocioNoDisponibleException excepcion) {
            observador.onError(error(Status.UNAVAILABLE, excepcion.getMessage()));
            return;
        } catch (IllegalArgumentException | DateTimeParseException | NullPointerException excepcion) {
            observador.onError(error(Status.INVALID_ARGUMENT, "Datos no válidos: " + excepcion.getMessage()));
            return;
        }
        observador.onNext(respuesta);
        observador.onCompleted();
    }

    private StatusRuntimeException error(Status estado, String mensaje) {
        return estado.withDescription(mensaje).asRuntimeException();
    }

    private String usuario() {
        return UsuarioGrpcInterceptor.USUARIO.get();
    }
}
