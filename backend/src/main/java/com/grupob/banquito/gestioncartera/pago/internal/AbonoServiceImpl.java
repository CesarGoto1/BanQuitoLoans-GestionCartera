package com.grupob.banquito.gestioncartera.pago.internal;

import com.grupob.banquito.gestioncartera.fechanegocio.FechaNegocioService;
import com.grupob.banquito.gestioncartera.operacion.DatosOperacion;
import com.grupob.banquito.gestioncartera.operacion.EstadoCartera;
import com.grupob.banquito.gestioncartera.operacion.EstadoCuota;
import com.grupob.banquito.gestioncartera.operacion.OperacionService;
import com.grupob.banquito.gestioncartera.pago.OrigenPago;
import com.grupob.banquito.gestioncartera.pago.PagoNoPermitidoException;
import com.grupob.banquito.gestioncartera.pago.PagoRecibido;
import com.grupob.banquito.gestioncartera.pago.PagoService;
import com.grupob.banquito.gestioncartera.pago.ResultadoPago;
import com.grupob.banquito.gestioncartera.parametro.CodigoParametro;
import com.grupob.banquito.gestioncartera.parametro.ParametroService;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AbonoServiceImpl implements AbonoService {

    private static final String PREFIJO_CLAVE = "ABO-";

    private final OperacionService operacionService;
    private final PagoService pagoService;
    private final PagoRepository pagoRepository;
    private final AbonoExtraordinarioRepository abonoExtraordinarioRepository;
    private final RegistroPago registroPago;
    private final ParametroService parametroService;
    private final FechaNegocioService fechaNegocioService;

    public AbonoServiceImpl(OperacionService operacionService, PagoService pagoService, PagoRepository pagoRepository,
            AbonoExtraordinarioRepository abonoExtraordinarioRepository, RegistroPago registroPago, ParametroService parametroService,
            FechaNegocioService fechaNegocioService) {
        this.operacionService = operacionService;
        this.pagoService = pagoService;
        this.pagoRepository = pagoRepository;
        this.abonoExtraordinarioRepository = abonoExtraordinarioRepository;
        this.registroPago = registroPago;
        this.parametroService = parametroService;
        this.fechaNegocioService = fechaNegocioService;
    }

    @Override
    @Transactional
    public RespuestaAbono registrar(String numeroOperacion, PeticionRegistrarAbono peticion, String usuario) {
        DatosOperacion operacion = operacionService.obtenerPorNumero(numeroOperacion);
        Optional<Pago> existente = pagoRepository.findByClaveIdempotencia(PREFIJO_CLAVE + peticion.claveIdempotencia());
        if (existente.isPresent()) {
            return respuestaRepetida(operacion, existente.get());
        }
        LocalDate fecha = fechaNegocioService.obtenerFechaActual();
        if (operacion.estadoCartera() == EstadoCartera.CANCELADA) {
            throw new PagoNoPermitidoException("La operación " + numeroOperacion + " ya está cancelada.");
        }
        if (!operacionService.listarCuotasVencidas(operacion.idOperacion(), fecha).isEmpty()
                || operacion.estadoCartera() != EstadoCartera.POR_VENCER) {
            ResultadoPago pago = pagoService.aplicarPago(new PagoRecibido(peticion.claveIdempotencia(), operacion.idOperacion(),
                    peticion.monto(), OrigenPago.ABONO_MANUAL, fecha, usuario));
            DatosOperacion actualizada = operacionService.obtener(operacion.idOperacion());
            return new RespuestaAbono(numeroOperacion, true, peticion.modalidad(), BigDecimal.ZERO, BigDecimal.ZERO,
                    operacion.saldoCapital(), actualizada.saldoCapital(), List.of(), List.of(), pago);
        }
        BigDecimal minimo = parametroService.obtenerValor(CodigoParametro.ABONO_MINIMO, fecha);
        if (peticion.monto().compareTo(minimo) < 0) {
            throw new PagoNoPermitidoException("El abono extraordinario debe ser de al menos USD " + minimo.toPlainString() + ".");
        }
        BigDecimal interes = operacionService.calcularInteresTranscurrido(operacion.idOperacion(), fecha);
        if (peticion.monto().compareTo(interes) <= 0) {
            throw new PagoNoPermitidoException("El abono debe ser mayor al interés devengado a la fecha (USD "
                    + interes.toPlainString() + ").");
        }
        BigDecimal capital = peticion.monto().subtract(interes);
        if (capital.compareTo(operacion.saldoCapital()) >= 0) {
            throw new PagoNoPermitidoException("El abono cubre toda la deuda: registre una cancelación anticipada.");
        }
        List<RespuestaCuotaComparada> anterior = tablaVigente(operacion.idOperacion());
        DatosOperacion actualizada = operacionService.recalcularPorAbono(operacion.idOperacion(), capital, peticion.modalidad(), fecha,
                usuario);
        Pago pago = registroPago.guardar(operacion.idOperacion(), null, PREFIJO_CLAVE + peticion.claveIdempotencia(),
                OrigenPago.ABONO_EXTRAORDINARIO, peticion.monto(), BigDecimal.ZERO, fecha, false,
                List.of(MovimientoPago.sinCuota(interes, capital)), usuario);
        OffsetDateTime ahora = OffsetDateTime.now();
        AbonoExtraordinario abono = new AbonoExtraordinario();
        abono.setIdOperacion(operacion.idOperacion());
        abono.setPago(pago);
        abono.setModalidad(peticion.modalidad());
        abono.setCapitalAbonado(capital);
        abono.setSaldoAnterior(operacion.saldoCapital());
        abono.setSaldoNuevo(actualizada.saldoCapital());
        abono.setFechaNegocio(fecha);
        abono.setUsuarioCreacion(usuario);
        abono.setFechaCreacion(ahora);
        abonoExtraordinarioRepository.save(abono);
        return new RespuestaAbono(numeroOperacion, false, peticion.modalidad(), interes, capital, operacion.saldoCapital(),
                actualizada.saldoCapital(), anterior, tablaVigente(operacion.idOperacion()), registroPago.convertir(pago, false));
    }

    private RespuestaAbono respuestaRepetida(DatosOperacion operacion, Pago pago) {
        if (!pago.getIdOperacion().equals(operacion.idOperacion())) {
            throw new PagoNoPermitidoException("La clave de idempotencia ya se usó en otra operación.");
        }
        ResultadoPago resultado = registroPago.convertir(pago, true);
        return abonoExtraordinarioRepository.findByPagoIdPago(pago.getIdPago())
                .map(abono -> new RespuestaAbono(operacion.numeroOperacion(), false, abono.getModalidad(),
                        pago.getMontoRecibido().subtract(abono.getCapitalAbonado()), abono.getCapitalAbonado(), abono.getSaldoAnterior(),
                        abono.getSaldoNuevo(), List.of(), tablaVigente(operacion.idOperacion()), resultado))
                .orElseGet(() -> new RespuestaAbono(operacion.numeroOperacion(), true, null, BigDecimal.ZERO, BigDecimal.ZERO,
                        operacion.saldoCapital(), operacion.saldoCapital(), List.of(), List.of(), resultado));
    }

    private List<RespuestaCuotaComparada> tablaVigente(Integer idOperacion) {
        return operacionService.listarCuotas(idOperacion).stream()
                .filter(cuota -> cuota.estadoCuota() != EstadoCuota.CANCELADA)
                .map(RespuestaCuotaComparada::desde)
                .toList();
    }
}
