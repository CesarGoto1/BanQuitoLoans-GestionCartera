package com.grupob.banquito.gestioncartera.pago.internal;

import com.grupob.banquito.gestioncartera.fechanegocio.FechaNegocioService;
import com.grupob.banquito.gestioncartera.operacion.AplicacionCuota;
import com.grupob.banquito.gestioncartera.operacion.CuotaOperacion;
import com.grupob.banquito.gestioncartera.operacion.DatosOperacion;
import com.grupob.banquito.gestioncartera.operacion.EstadoCartera;
import com.grupob.banquito.gestioncartera.operacion.OperacionService;
import com.grupob.banquito.gestioncartera.pago.OrigenPago;
import com.grupob.banquito.gestioncartera.pago.PagoNoPermitidoException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CancelacionServiceImpl implements CancelacionService {

    private static final String PREFIJO_CLAVE = "CAN-";

    private final OperacionService operacionService;
    private final PagoRepository pagoRepository;
    private final DetallePagoRepository detallePagoRepository;
    private final CancelacionAnticipadaRepository cancelacionAnticipadaRepository;
    private final RegistroPago registroPago;
    private final FechaNegocioService fechaNegocioService;

    public CancelacionServiceImpl(OperacionService operacionService, PagoRepository pagoRepository,
            DetallePagoRepository detallePagoRepository, CancelacionAnticipadaRepository cancelacionAnticipadaRepository,
            RegistroPago registroPago, FechaNegocioService fechaNegocioService) {
        this.operacionService = operacionService;
        this.pagoRepository = pagoRepository;
        this.detallePagoRepository = detallePagoRepository;
        this.cancelacionAnticipadaRepository = cancelacionAnticipadaRepository;
        this.registroPago = registroPago;
        this.fechaNegocioService = fechaNegocioService;
    }

    @Override
    @Transactional(readOnly = true)
    public RespuestaLiquidacion consultar(String numeroOperacion) {
        DatosOperacion operacion = operacionService.obtenerPorNumero(numeroOperacion);
        LocalDate fecha = fechaNegocioService.obtenerFechaActual();
        return liquidar(operacion, fecha, cuotasVencidas(operacion, fecha));
    }

    @Override
    @Transactional
    public RespuestaCancelacion cancelar(String numeroOperacion, PeticionCancelarOperacion peticion, String usuario) {
        DatosOperacion operacion = operacionService.obtenerPorNumero(numeroOperacion);
        Optional<Pago> existente = pagoRepository.findByClaveIdempotencia(PREFIJO_CLAVE + peticion.claveIdempotencia());
        if (existente.isPresent()) {
            return respuestaRepetida(operacion, existente.get());
        }
        LocalDate fecha = fechaNegocioService.obtenerFechaActual();
        List<CuotaOperacion> vencidas = cuotasVencidas(operacion, fecha);
        RespuestaLiquidacion liquidacion = liquidar(operacion, fecha, vencidas);
        if (peticion.valorCancelacion().compareTo(liquidacion.valorCancelacion()) != 0) {
            throw new PagoNoPermitidoException("El valor de cancelación a la fecha es USD "
                    + liquidacion.valorCancelacion().toPlainString() + "; vuelva a consultar la liquidación.");
        }
        List<AplicacionCuota> aplicaciones = vencidas.stream()
                .map(cuota -> new AplicacionCuota(cuota.idCuota(), cuota.numeroCuota(), cuota.seguroPendiente(), cuota.moraPendiente(),
                        cuota.interesPendiente(), cuota.capitalPendiente(), false))
                .toList();
        BigDecimal capitalVencido = sumar(vencidas, CuotaOperacion::capitalPendiente);
        operacionService.liquidar(operacion.idOperacion(), aplicaciones, fecha, usuario);
        List<MovimientoPago> movimientos = new ArrayList<>(aplicaciones.stream().map(MovimientoPago::desde).toList());
        movimientos.add(MovimientoPago.sinCuota(liquidacion.interesDevengado(), operacion.saldoCapital().subtract(capitalVencido)));
        Pago pago = registroPago.guardar(operacion.idOperacion(), null, PREFIJO_CLAVE + peticion.claveIdempotencia(),
                OrigenPago.CANCELACION_ANTICIPADA, liquidacion.valorCancelacion(), BigDecimal.ZERO, fecha,
                operacion.estadoCartera() == EstadoCartera.CASTIGADA, movimientos, usuario);
        CancelacionAnticipada cancelacion = new CancelacionAnticipada();
        cancelacion.setIdOperacion(operacion.idOperacion());
        cancelacion.setPago(pago);
        cancelacion.setValorCancelacion(liquidacion.valorCancelacion());
        cancelacion.setFechaNegocio(fecha);
        cancelacion.setUsuarioCreacion(usuario);
        cancelacion.setFechaCreacion(OffsetDateTime.now());
        cancelacionAnticipadaRepository.save(cancelacion);
        return new RespuestaCancelacion(liquidacion, registroPago.convertir(pago, false));
    }

    private List<CuotaOperacion> cuotasVencidas(DatosOperacion operacion, LocalDate fecha) {
        if (operacion.estadoCartera() == EstadoCartera.CANCELADA) {
            throw new PagoNoPermitidoException("La operación " + operacion.numeroOperacion() + " ya está cancelada.");
        }
        return operacionService.listarCuotasVencidas(operacion.idOperacion(), fecha);
    }

    private RespuestaLiquidacion liquidar(DatosOperacion operacion, LocalDate fecha, List<CuotaOperacion> vencidas) {
        BigDecimal capital = operacion.saldoCapital();
        BigDecimal interesDevengado = operacionService.calcularInteresTranscurrido(operacion.idOperacion(), fecha);
        BigDecimal seguro = sumar(vencidas, CuotaOperacion::seguroPendiente);
        BigDecimal interes = sumar(vencidas, CuotaOperacion::interesPendiente);
        BigDecimal mora = sumar(vencidas, CuotaOperacion::moraPendiente);
        BigDecimal valor = capital.add(interesDevengado).add(seguro).add(interes).add(mora).setScale(2, RoundingMode.HALF_UP);
        return new RespuestaLiquidacion(operacion.numeroOperacion(), fecha, capital, interesDevengado, seguro, interes, mora, valor);
    }

    private RespuestaCancelacion respuestaRepetida(DatosOperacion operacion, Pago pago) {
        if (!pago.getIdOperacion().equals(operacion.idOperacion())) {
            throw new PagoNoPermitidoException("La clave de idempotencia ya se usó en otra operación.");
        }
        List<DetallePago> detalles = detallePagoRepository.findByPagoIdPagoOrderByIdDetallePago(pago.getIdPago());
        List<DetallePago> deCuotas = detalles.stream().filter(detalle -> detalle.getIdCuota() != null).toList();
        BigDecimal interesDevengado = detalles.stream()
                .filter(detalle -> detalle.getIdCuota() == null)
                .map(DetallePago::getAplicadoInteres)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        RespuestaLiquidacion liquidacion = new RespuestaLiquidacion(operacion.numeroOperacion(), pago.getFechaPago(),
                sumarDetalles(detalles, DetallePago::getAplicadoCapital), interesDevengado,
                sumarDetalles(deCuotas, DetallePago::getAplicadoSeguro), sumarDetalles(deCuotas, DetallePago::getAplicadoInteres),
                sumarDetalles(deCuotas, DetallePago::getAplicadoMora), pago.getMontoRecibido());
        return new RespuestaCancelacion(liquidacion, registroPago.convertir(pago, true));
    }

    private BigDecimal sumar(List<CuotaOperacion> cuotas, Function<CuotaOperacion, BigDecimal> rubro) {
        return cuotas.stream().map(rubro).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal sumarDetalles(List<DetallePago> detalles, Function<DetallePago, BigDecimal> rubro) {
        return detalles.stream().map(rubro).reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
