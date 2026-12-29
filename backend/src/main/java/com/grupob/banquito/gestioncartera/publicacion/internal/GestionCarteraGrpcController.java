package com.grupob.banquito.gestioncartera.publicacion.internal;

import com.grupob.banquito.gestioncartera.contabilidad.ContabilidadNoDisponibleException;
import com.grupob.banquito.gestioncartera.devengo.DevengoService;
import com.grupob.banquito.gestioncartera.devengo.ResultadoDevengo;
import com.grupob.banquito.gestioncartera.fechanegocio.FechaNegocioNoDisponibleException;
import com.grupob.banquito.gestioncartera.fotografia.ClasificacionFotografia;
import com.grupob.banquito.gestioncartera.fotografia.FotografiaDia;
import com.grupob.banquito.gestioncartera.fotografia.FotografiaService;
import com.grupob.banquito.gestioncartera.fotografia.OperacionFotografiada;
import com.grupob.banquito.gestioncartera.fotografia.ResultadoRegistroFotografia;
import com.grupob.banquito.gestioncartera.grpc.CorteCartera;
import com.grupob.banquito.gestioncartera.grpc.CuotaPorCobrar;
import com.grupob.banquito.gestioncartera.grpc.CuotaVencida;
import com.grupob.banquito.gestioncartera.grpc.DetallePago;
import com.grupob.banquito.gestioncartera.grpc.GestionCarteraGrpcGrpc;
import com.grupob.banquito.gestioncartera.grpc.Operacion;
import com.grupob.banquito.gestioncartera.grpc.OperacionFotografia;
import com.grupob.banquito.gestioncartera.grpc.PeticionAplicarPago;
import com.grupob.banquito.gestioncartera.grpc.PeticionCambiarEstadoOperacion;
import com.grupob.banquito.gestioncartera.grpc.PeticionConsultarMoraCliente;
import com.grupob.banquito.gestioncartera.grpc.PeticionEjecutarEtapaCierre;
import com.grupob.banquito.gestioncartera.grpc.PeticionFotografiaCartera;
import com.grupob.banquito.gestioncartera.grpc.PeticionListarCuotasPorCobrar;
import com.grupob.banquito.gestioncartera.grpc.PeticionListarCuotasVencidas;
import com.grupob.banquito.gestioncartera.grpc.PeticionListarOperacionesVigentes;
import com.grupob.banquito.gestioncartera.grpc.PeticionListarOperacionesConCuotasVencidas;
import com.grupob.banquito.gestioncartera.grpc.PeticionObtenerCorteCartera;
import com.grupob.banquito.gestioncartera.grpc.PeticionObtenerSaldoOperacion;
import com.grupob.banquito.gestioncartera.grpc.PeticionReestructurarOperacion;
import com.grupob.banquito.gestioncartera.grpc.PeticionRefinanciarOperacion;
import com.grupob.banquito.gestioncartera.grpc.PeticionRegistrarFotografiaCartera;
import com.grupob.banquito.gestioncartera.grpc.PeticionRegistrarMora;
import com.grupob.banquito.gestioncartera.grpc.RespuestaAplicarPago;
import com.grupob.banquito.gestioncartera.grpc.RespuestaCambiarEstadoOperacion;
import com.grupob.banquito.gestioncartera.grpc.RespuestaConsultarMoraCliente;
import com.grupob.banquito.gestioncartera.grpc.RespuestaEjecutarEtapaCierre;
import com.grupob.banquito.gestioncartera.grpc.RespuestaFotografiaCartera;
import com.grupob.banquito.gestioncartera.grpc.RespuestaListarCuotasPorCobrar;
import com.grupob.banquito.gestioncartera.grpc.RespuestaListarCuotasVencidas;
import com.grupob.banquito.gestioncartera.grpc.RespuestaListarOperacionesConCuotasVencidas;
import com.grupob.banquito.gestioncartera.grpc.RespuestaListarOperacionesVigentes;
import com.grupob.banquito.gestioncartera.grpc.RespuestaObtenerCorteCartera;
import com.grupob.banquito.gestioncartera.grpc.RespuestaObtenerSaldoOperacion;
import com.grupob.banquito.gestioncartera.grpc.RespuestaRegistrarFotografiaCartera;
import com.grupob.banquito.gestioncartera.grpc.RespuestaRegistrarMora;
import com.grupob.banquito.gestioncartera.operacion.CambioEstado;
import com.grupob.banquito.gestioncartera.operacion.DatosOperacion;
import com.grupob.banquito.gestioncartera.operacion.EstadoCartera;
import com.grupob.banquito.gestioncartera.operacion.MoraCliente;
import com.grupob.banquito.gestioncartera.operacion.MoraCuota;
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
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.UUID;
import java.util.function.Supplier;
import org.springframework.grpc.server.service.GrpcService;

@GrpcService
public class GestionCarteraGrpcController extends GestionCarteraGrpcGrpc.GestionCarteraGrpcImplBase {

    private static final String ETAPA_DEVENGO = "DEVENGO";

    private final OperacionService operacionService;
    private final PagoService pagoService;
    private final DevengoService devengoService;
    private final FotografiaService fotografiaService;

    public GestionCarteraGrpcController(OperacionService operacionService, PagoService pagoService, DevengoService devengoService,
            FotografiaService fotografiaService) {
        this.operacionService = operacionService;
        this.pagoService = pagoService;
        this.devengoService = devengoService;
        this.fotografiaService = fotografiaService;
    }

    @Override
    public void obtenerSaldoOperacion(PeticionObtenerSaldoOperacion peticion, StreamObserver<RespuestaObtenerSaldoOperacion> observador) {
        responder(observador, () -> RespuestaObtenerSaldoOperacion.newBuilder()
                .setOperacion(convertir(operacionService.obtener(peticion.getIdOperacion())))
                .build());
    }

    @Override
    public void listarCuotasPorCobrar(PeticionListarCuotasPorCobrar peticion, StreamObserver<RespuestaListarCuotasPorCobrar> observador) {
        responder(observador, () -> RespuestaListarCuotasPorCobrar.newBuilder()
                .addAllCuotas(operacionService.listarCuotasPorCobrar(leerFecha(peticion.getFecha())).stream()
                        .map(cuota -> CuotaPorCobrar.newBuilder()
                                .setIdOperacion(cuota.idOperacion())
                                .setNumeroOperacion(cuota.numeroOperacion())
                                .setCedulaCliente(cuota.cedulaCliente())
                                .setCuentaDestino(cuota.cuentaDestino())
                                .setNumeroCuota(cuota.numeroCuota())
                                .setFechaVencimiento(cuota.fechaVencimiento().toString())
                                .setValorPendiente(cuota.valorPendiente().toPlainString())
                                .build())
                        .toList())
                .build());
    }

    @Override
    public void listarOperacionesConCuotasVencidas(PeticionListarOperacionesConCuotasVencidas peticion,
            StreamObserver<RespuestaListarOperacionesConCuotasVencidas> observador) {
        responder(observador, () -> RespuestaListarOperacionesConCuotasVencidas.newBuilder()
                .addAllIdsOperacion(operacionService.listarOperacionesConCuotasVencidas(leerFecha(peticion.getFecha())))
                .build());
    }

    @Override
    public void listarCuotasVencidas(PeticionListarCuotasVencidas peticion, StreamObserver<RespuestaListarCuotasVencidas> observador) {
        responder(observador, () -> RespuestaListarCuotasVencidas.newBuilder()
                .addAllCuotas(operacionService.listarCuotasVencidas(peticion.getIdOperacion(), leerFecha(peticion.getFecha())).stream()
                        .map(cuota -> CuotaVencida.newBuilder()
                                .setNumeroCuota(cuota.numeroCuota())
                                .setFechaVencimiento(cuota.fechaVencimiento().toString())
                                .setCapitalPendiente(cuota.capitalPendiente().toPlainString())
                                .setInteresPendiente(cuota.interesPendiente().toPlainString())
                                .setSeguroPendiente(cuota.seguroPendiente().toPlainString())
                                .setMoraAcumulada(cuota.moraAcumulada().toPlainString())
                                .setMoraPagada(cuota.moraPagada().toPlainString())
                                .build())
                        .toList())
                .build());
    }

    @Override
    public void aplicarPago(PeticionAplicarPago peticion, StreamObserver<RespuestaAplicarPago> observador) {
        responder(observador, () -> {
            ResultadoPago resultado = pagoService.aplicarPago(new PagoRecibido(UUID.fromString(peticion.getUuidCobro()),
                    resolverOperacion(peticion), new BigDecimal(peticion.getMonto()), OrigenPago.valueOf(peticion.getOrigenPago()),
                    leerFecha(peticion.getFechaPago()), usuario()));
            return RespuestaAplicarPago.newBuilder()
                    .setIdPago(resultado.idPago())
                    .setMontoRecibido(resultado.montoRecibido().toPlainString())
                    .setMontoAplicado(resultado.montoAplicado().toPlainString())
                    .setExcedenteDevuelto(resultado.excedenteDevuelto().toPlainString())
                    .setEsRecuperacion(resultado.esRecuperacion())
                    .setRepetido(resultado.repetido())
                    .setEstadoCartera(resultado.estadoCartera().name())
                    .addAllDetalles(resultado.detalles().stream().map(this::convertir).toList())
                    .build();
        });
    }

    @Override
    public void registrarMora(PeticionRegistrarMora peticion, StreamObserver<RespuestaRegistrarMora> observador) {
        responder(observador, () -> {
            DatosOperacion operacion = operacionService.registrarMora(peticion.getIdOperacion(), peticion.getDiasMora(),
                    peticion.getMorasList().stream()
                            .map(mora -> new MoraCuota(mora.getNumeroCuota(), new BigDecimal(mora.getMoraAcumulada())))
                            .toList(),
                    leerFecha(peticion.getFecha()), usuario());
            return RespuestaRegistrarMora.newBuilder()
                    .setIdOperacion(operacion.idOperacion())
                    .setDiasMora(operacion.diasMora())
                    .build();
        });
    }

    @Override
    public void cambiarEstadoOperacion(PeticionCambiarEstadoOperacion peticion, StreamObserver<RespuestaCambiarEstadoOperacion> observador) {
        responder(observador, () -> {
            CambioEstado cambio = operacionService.cambiarEstado(peticion.getIdOperacion(), EstadoCartera.valueOf(peticion.getEstadoCartera()),
                    peticion.getMotivo(), leerFecha(peticion.getFecha()), usuario());
            return RespuestaCambiarEstadoOperacion.newBuilder()
                    .setIdOperacion(cambio.idOperacion())
                    .setEstadoAnterior(cambio.estadoAnterior().name())
                    .setEstadoCartera(cambio.estadoCartera().name())
                    .build();
        });
    }

    @Override
    public void ejecutarEtapaCierre(PeticionEjecutarEtapaCierre peticion, StreamObserver<RespuestaEjecutarEtapaCierre> observador) {
        responder(observador, () -> {
            if (!ETAPA_DEVENGO.equals(peticion.getEtapa())) {
                throw new IllegalArgumentException("Gestión de Cartera solo ejecuta la etapa " + ETAPA_DEVENGO + " del cierre.");
            }
            ResultadoDevengo resultado = devengoService.ejecutar(leerFecha(peticion.getFecha()), usuario());
            return RespuestaEjecutarEtapaCierre.newBuilder()
                    .setEtapa(ETAPA_DEVENGO)
                    .setFecha(resultado.fecha().toString())
                    .setOperacionesProcesadas(resultado.operacionesProcesadas())
                    .setInteresReconocido(resultado.interesReconocido().toPlainString())
                    .setInteresCuentasOrden(resultado.interesCuentasOrden().toPlainString())
                    .setAjustesDevengo(resultado.ajustesDevengo().toPlainString())
                    .build();
        });
    }

    @Override
    public void obtenerCorteCartera(PeticionObtenerCorteCartera peticion, StreamObserver<RespuestaObtenerCorteCartera> observador) {
        responder(observador, () -> RespuestaObtenerCorteCartera.newBuilder()
                .addAllCortes(operacionService.obtenerCorte().stream()
                        .map(corte -> CorteCartera.newBuilder()
                                .setEstadoCartera(corte.estadoCartera().name())
                                .setOperaciones((int) corte.operaciones())
                                .setSaldoCapital(corte.saldoCapital().toPlainString())
                                .build())
                        .toList())
                .build());
    }

    @Override
    public void consultarMoraCliente(PeticionConsultarMoraCliente peticion, StreamObserver<RespuestaConsultarMoraCliente> observador) {
        responder(observador, () -> {
            MoraCliente mora = operacionService.consultarMoraCliente(peticion.getCedulaCliente());
            return RespuestaConsultarMoraCliente.newBuilder()
                    .setTieneMora(mora.tieneMora())
                    .setDiasMoraMaximo(mora.diasMoraMaximo())
                    .build();
        });
    }

    @Override
    public void listarOperacionesVigentes(PeticionListarOperacionesVigentes peticion,
            StreamObserver<RespuestaListarOperacionesVigentes> observador) {
        responder(observador, () -> RespuestaListarOperacionesVigentes.newBuilder()
                .addAllOperaciones(operacionService.listarVigentes().stream().map(this::convertir).toList())
                .build());
    }

    @Override
    public void reestructurarOperacion(PeticionReestructurarOperacion peticion, StreamObserver<RespuestaObtenerSaldoOperacion> observador) {
        responder(observador, () -> RespuestaObtenerSaldoOperacion.newBuilder()
                .setOperacion(convertir(operacionService.reestructurar(peticion.getIdOperacion(), peticion.getPlazoRestante(),
                        peticion.getGraciaMeses(), peticion.getMotivo(), leerFecha(peticion.getFecha()), usuario())))
                .build());
    }

    @Override
    public void refinanciarOperacion(PeticionRefinanciarOperacion peticion, StreamObserver<RespuestaObtenerSaldoOperacion> observador) {
        responder(observador, () -> RespuestaObtenerSaldoOperacion.newBuilder()
                .setOperacion(convertir(operacionService.refinanciar(peticion.getIdOperacion(), peticion.getPlazoMeses(),
                        leerFecha(peticion.getFecha()), usuario())))
                .build());
    }

    @Override
    public void registrarFotografiaCartera(PeticionRegistrarFotografiaCartera peticion,
            StreamObserver<RespuestaRegistrarFotografiaCartera> observador) {
        responder(observador, () -> {
            ResultadoRegistroFotografia resultado = fotografiaService.registrar(leerFecha(peticion.getFechaCorte()),
                    peticion.getOperacionesList().stream()
                            .map(operacion -> new ClasificacionFotografia(operacion.getIdOperacion(), operacion.getCodigoTramo(),
                                    new BigDecimal(operacion.getValorProvision())))
                            .toList(),
                    usuario());
            return RespuestaRegistrarFotografiaCartera.newBuilder()
                    .setFechaCorte(resultado.fechaCorte().toString())
                    .setOperaciones(resultado.operaciones())
                    .setRepetida(resultado.repetida())
                    .build();
        });
    }

    @Override
    public void consultarFotografiaCartera(PeticionFotografiaCartera peticion, StreamObserver<RespuestaFotografiaCartera> observador) {
        responder(observador, () -> {
            FotografiaDia fotografia = fotografiaService.consultar(leerFecha(peticion.getFechaCorte()));
            return RespuestaFotografiaCartera.newBuilder()
                    .setConfirmada(fotografia.confirmada())
                    .addAllOperaciones(fotografia.operaciones().stream().map(this::convertir).toList())
                    .build();
        });
    }

    private Integer resolverOperacion(PeticionAplicarPago peticion) {
        if (peticion.getIdOperacion() > 0) {
            return peticion.getIdOperacion();
        }
        DatosOperacion operacion = operacionService.obtenerPorNumero(peticion.getNumeroOperacion());
        if (!peticion.getCedulaCliente().isBlank() && !peticion.getCedulaCliente().equals(operacion.cedulaCliente())) {
            throw new TitularNoCorrespondeException("La identificación " + peticion.getCedulaCliente()
                    + " no corresponde al titular de la operación " + operacion.numeroOperacion() + ".");
        }
        return operacion.idOperacion();
    }

    private <R> void responder(StreamObserver<R> observador, Supplier<R> accion) {
        R respuesta;
        try {
            respuesta = accion.get();
        } catch (OperacionNoEncontradaException excepcion) {
            observador.onError(error(Status.NOT_FOUND, excepcion.getMessage()));
            return;
        } catch (TitularNoCorrespondeException excepcion) {
            observador.onError(error(Status.PERMISSION_DENIED, excepcion.getMessage()));
            return;
        } catch (OperacionNoPermitidaException | PagoNoPermitidoException excepcion) {
            observador.onError(error(Status.FAILED_PRECONDITION, excepcion.getMessage()));
            return;
        } catch (ParametroNoDisponibleException | FechaNegocioNoDisponibleException | ContabilidadNoDisponibleException excepcion) {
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

    private LocalDate leerFecha(String fecha) {
        return LocalDate.parse(fecha);
    }

    private String usuario() {
        return UsuarioGrpcInterceptor.USUARIO.get();
    }

    private Operacion convertir(DatosOperacion operacion) {
        return Operacion.newBuilder()
                .setIdOperacion(operacion.idOperacion())
                .setNumeroOperacion(operacion.numeroOperacion())
                .setIdCliente(operacion.idCliente())
                .setCedulaCliente(operacion.cedulaCliente())
                .setMontoAprobado(operacion.montoAprobado().toPlainString())
                .setSaldoCapital(operacion.saldoCapital().toPlainString())
                .setDiasMora(operacion.diasMora())
                .setEstadoCartera(operacion.estadoCartera().name())
                .setTasaNominal(operacion.tasaNominal().toPlainString())
                .setFechaDesembolso(operacion.fechaDesembolso().toString())
                .setSistemaAmortizacion(operacion.sistemaAmortizacion().name())
                .setPlazoMeses(operacion.plazoMeses())
                .setIdSolicitud(operacion.idSolicitud())
                .build();
    }

    private OperacionFotografia convertir(OperacionFotografiada operacion) {
        return OperacionFotografia.newBuilder()
                .setIdOperacion(operacion.idOperacion())
                .setIdCliente(operacion.idCliente())
                .setCodigoTramo(operacion.codigoTramo())
                .setEstadoCartera(operacion.estadoCartera().name())
                .setDiasMora(operacion.diasMora())
                .setSaldoCapital(operacion.saldoCapital().toPlainString())
                .setValorProvision(operacion.valorProvision().toPlainString())
                .setMontoOriginal(operacion.montoOriginal().toPlainString())
                .setPlazoMeses(operacion.plazoMeses())
                .setSistemaAmortizacion(operacion.sistemaAmortizacion().name())
                .setNumeroOperacion(operacion.numeroOperacion())
                .setInteresDevengadoAcumulado(operacion.interesDevengadoAcumulado().toPlainString())
                .setMoraAcumulada(operacion.moraAcumulada().toPlainString())
                .build();
    }

    private DetallePago convertir(DetalleAplicado detalle) {
        return DetallePago.newBuilder()
                .setNumeroCuota(detalle.numeroCuota() == null ? 0 : detalle.numeroCuota())
                .setAplicadoSeguro(detalle.aplicadoSeguro().toPlainString())
                .setAplicadoMora(detalle.aplicadoMora().toPlainString())
                .setAplicadoInteres(detalle.aplicadoInteres().toPlainString())
                .setAplicadoCapital(detalle.aplicadoCapital().toPlainString())
                .setAnticipado(detalle.anticipado().toPlainString())
                .build();
    }
}
