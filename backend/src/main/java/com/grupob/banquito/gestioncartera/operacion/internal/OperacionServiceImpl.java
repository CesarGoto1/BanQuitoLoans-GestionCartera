package com.grupob.banquito.gestioncartera.operacion.internal;

import com.grupob.banquito.gestioncartera.contabilidad.RegistroContableService;
import com.grupob.banquito.gestioncartera.contabilidad.SolucionSaludContable;
import com.grupob.banquito.gestioncartera.operacion.AplicacionCuota;
import com.grupob.banquito.gestioncartera.operacion.CambioEstado;
import com.grupob.banquito.gestioncartera.operacion.CorteCartera;
import com.grupob.banquito.gestioncartera.operacion.CuotaOperacion;
import com.grupob.banquito.gestioncartera.operacion.CuotaPorCobrar;
import com.grupob.banquito.gestioncartera.operacion.CuotaQueVence;
import com.grupob.banquito.gestioncartera.operacion.DatosOperacion;
import com.grupob.banquito.gestioncartera.operacion.EstadoCartera;
import com.grupob.banquito.gestioncartera.operacion.EstadoCuota;
import com.grupob.banquito.gestioncartera.operacion.ModalidadAbono;
import com.grupob.banquito.gestioncartera.operacion.MoraCliente;
import com.grupob.banquito.gestioncartera.operacion.MoraCuota;
import com.grupob.banquito.gestioncartera.operacion.MoraPendiente;
import com.grupob.banquito.gestioncartera.operacion.OperacionNoEncontradaException;
import com.grupob.banquito.gestioncartera.operacion.OperacionNoPermitidaException;
import com.grupob.banquito.gestioncartera.operacion.OperacionNueva;
import com.grupob.banquito.gestioncartera.operacion.OperacionReporte;
import com.grupob.banquito.gestioncartera.operacion.OperacionService;
import com.grupob.banquito.gestioncartera.parametro.CodigoParametro;
import com.grupob.banquito.gestioncartera.parametro.ParametroService;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OperacionServiceImpl implements OperacionService {

    private static final Set<EstadoCuota> ESTADOS_PENDIENTES = Set.of(EstadoCuota.PENDIENTE, EstadoCuota.PAGO_PARCIAL);
    private static final Set<EstadoCartera> ESTADOS_QUE_DEVENGAN = Set.of(EstadoCartera.POR_VENCER, EstadoCartera.VENCIDA, EstadoCartera.EN_LITIGIO);
    private static final Set<EstadoCartera> ESTADOS_VIGENTES = Set.of(EstadoCartera.POR_VENCER, EstadoCartera.VENCIDA,
            EstadoCartera.EN_LITIGIO, EstadoCartera.CASTIGADA);
    private static final String FORMATO_NUMERO_OPERACION = "OP-%d-%06d";
    private static final int MAXIMO_GRACIA_MESES = 3;
    private static final int BASE_SOLICITUD_REFINANCIAMIENTO = 900_000_000;

    private final OperacionRepository operacionRepository;
    private final CuotaRepository cuotaRepository;
    private final CambioEstadoOperacionRepository cambioEstadoOperacionRepository;
    private final CalculadoraAmortizacion calculadoraAmortizacion;
    private final ParametroService parametroService;
    private final RegistroAutorizacion registroAutorizacion;
    private final RegistroContableService registroContableService;

    public OperacionServiceImpl(OperacionRepository operacionRepository, CuotaRepository cuotaRepository,
            CambioEstadoOperacionRepository cambioEstadoOperacionRepository, CalculadoraAmortizacion calculadoraAmortizacion,
            ParametroService parametroService, RegistroAutorizacion registroAutorizacion,
            RegistroContableService registroContableService) {
        this.operacionRepository = operacionRepository;
        this.cuotaRepository = cuotaRepository;
        this.cambioEstadoOperacionRepository = cambioEstadoOperacionRepository;
        this.calculadoraAmortizacion = calculadoraAmortizacion;
        this.parametroService = parametroService;
        this.registroAutorizacion = registroAutorizacion;
        this.registroContableService = registroContableService;
    }

    @Override
    @Transactional
    public DatosOperacion crear(OperacionNueva nueva, String usuario) {
        BigDecimal tasaMensual = calculadoraAmortizacion.calcularTasaMensual(nueva.teaAsignada());
        BigDecimal seguroMensual = nueva.montoAprobado().multiply(nueva.factorSeguro()).setScale(2, RoundingMode.HALF_UP);
        BigDecimal contribucionSolca = nueva.montoAprobado().multiply(nueva.porcentajeSolca()).setScale(2, RoundingMode.HALF_UP);
        OffsetDateTime ahora = OffsetDateTime.now();
        Operacion operacion = new Operacion();
        operacion.setNumeroOperacion(FORMATO_NUMERO_OPERACION.formatted(nueva.fechaDesembolso().getYear(), nueva.idSolicitud()));
        operacion.setIdSolicitud(nueva.idSolicitud());
        operacion.setUuidDecision(nueva.uuidDecision());
        operacion.setIdCliente(nueva.idCliente());
        operacion.setCedulaCliente(nueva.cedulaCliente());
        operacion.setCuentaDestino(nueva.cuentaDestino());
        operacion.setMontoAprobado(nueva.montoAprobado());
        operacion.setPlazoMeses(nueva.plazoMeses());
        operacion.setSistemaAmortizacion(nueva.sistemaAmortizacion());
        operacion.setTeaAsignada(nueva.teaAsignada());
        operacion.setTasaNominal(calculadoraAmortizacion.expresarPorcentaje(calculadoraAmortizacion.calcularTasaNominal(nueva.teaAsignada())));
        operacion.setTasaMensual(calculadoraAmortizacion.expresarPorcentaje(tasaMensual));
        operacion.setFactorSeguro(nueva.factorSeguro());
        operacion.setSeguroMensual(seguroMensual);
        operacion.setPorcentajeSolca(nueva.porcentajeSolca());
        operacion.setContribucionSolca(contribucionSolca);
        operacion.setMontoNeto(nueva.montoAprobado().subtract(contribucionSolca));
        operacion.setSaldoCapital(nueva.montoAprobado());
        operacion.setDiasMora(0);
        operacion.setEstadoCartera(EstadoCartera.POR_VENCER);
        operacion.setFechaDesembolso(nueva.fechaDesembolso());
        operacion.setVersionIntegridad(0);
        operacion.setUsuarioCreacion(usuario);
        operacion.setFechaCreacion(ahora);
        Operacion guardada = operacionRepository.save(operacion);
        List<CuotaCalculada> tabla = calculadoraAmortizacion.generarTabla(nueva.montoAprobado(), nueva.plazoMeses(),
                nueva.sistemaAmortizacion(), tasaMensual, seguroMensual, nueva.fechaDesembolso());
        cuotaRepository.saveAll(tabla.stream().map(calculada -> crearCuota(guardada, calculada, usuario, ahora)).toList());
        registrarCambio(guardada, null, EstadoCartera.POR_VENCER, "DESEMBOLSO", nueva.fechaDesembolso(), usuario);
        return convertir(guardada);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<DatosOperacion> buscarPorSolicitud(Integer idSolicitud) {
        return operacionRepository.findByIdSolicitud(idSolicitud).map(this::convertir);
    }

    @Override
    @Transactional(readOnly = true)
    public DatosOperacion obtener(Integer idOperacion) {
        return convertir(buscarOperacion(idOperacion));
    }

    @Override
    @Transactional(readOnly = true)
    public DatosOperacion obtenerPorNumero(String numeroOperacion) {
        return convertir(buscarPorNumero(numeroOperacion));
    }

    @Override
    @Transactional(readOnly = true)
    public DatosOperacion obtenerDelCliente(String numeroOperacion, String cedulaCliente) {
        Operacion operacion = buscarPorNumero(numeroOperacion);
        if (!operacion.getCedulaCliente().equals(cedulaCliente)) {
            throw new OperacionNoEncontradaException("No existe la operación " + numeroOperacion + ".");
        }
        return convertir(operacion);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<DatosOperacion> listarDelCliente(String cedulaCliente, Pageable paginacion) {
        return operacionRepository.findByCedulaCliente(cedulaCliente, paginacion).map(this::convertir);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<DatosOperacion> buscar(String cedulaCliente, EstadoCartera estadoCartera, Pageable paginacion) {
        boolean conCedula = cedulaCliente != null && !cedulaCliente.isBlank();
        Page<Operacion> pagina;
        if (conCedula && estadoCartera != null) {
            pagina = operacionRepository.findByCedulaClienteAndEstadoCartera(cedulaCliente, estadoCartera, paginacion);
        } else if (conCedula) {
            pagina = operacionRepository.findByCedulaCliente(cedulaCliente, paginacion);
        } else if (estadoCartera != null) {
            pagina = operacionRepository.findByEstadoCartera(estadoCartera, paginacion);
        } else {
            pagina = operacionRepository.findAll(paginacion);
        }
        return pagina.map(this::convertir);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DatosOperacion> listarVigentes() {
        return operacionRepository.findByEstadoCarteraNotOrderByIdOperacion(EstadoCartera.CANCELADA).stream()
                .map(this::convertir)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<OperacionReporte> listarParaReporte(Collection<Integer> idsOperacion) {
        return operacionRepository.findAllById(idsOperacion).stream().map(this::convertirReporte).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<OperacionReporte> listarCanceladas(LocalDate desde, LocalDate hasta) {
        return operacionRepository.findByEstadoCarteraAndFechaCancelacionBetweenOrderByIdOperacion(EstadoCartera.CANCELADA, desde, hasta)
                .stream()
                .map(this::convertirReporte)
                .toList();
    }

    private OperacionReporte convertirReporte(Operacion operacion) {
        return new OperacionReporte(operacion.getIdOperacion(), operacion.getNumeroOperacion(), operacion.getCedulaCliente(),
                operacion.getMontoAprobado(), operacion.getFechaDesembolso(), operacion.getFechaCancelacion(),
                operacion.getMontoCastigado());
    }

    @Override
    @Transactional(readOnly = true)
    public List<MoraPendiente> listarMoraPendiente() {
        return cuotaRepository.listarMoraPendiente();
    }

    @Override
    @Transactional(readOnly = true)
    public List<CuotaOperacion> listarCuotas(Integer idOperacion) {
        buscarOperacion(idOperacion);
        return cuotaRepository.findByOperacionIdOperacionOrderByNumeroCuota(idOperacion).stream().map(this::convertir).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<CuotaOperacion> listarCuotasPendientes(Integer idOperacion) {
        return cuotaRepository.findByOperacionIdOperacionAndEstadoCuotaInOrderByNumeroCuota(idOperacion, ESTADOS_PENDIENTES)
                .stream().map(this::convertir).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<CuotaOperacion> listarCuotasVencidas(Integer idOperacion, LocalDate fecha) {
        buscarOperacion(idOperacion);
        return cuotaRepository.findByOperacionIdOperacionAndEstadoCuotaInAndFechaVencimientoBeforeOrderByNumeroCuota(
                idOperacion, ESTADOS_PENDIENTES, fecha).stream().map(this::convertir).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Integer> listarOperacionesConCuotasVencidas(LocalDate fecha) {
        return cuotasExigibles(fecha.minusDays(1)).stream()
                .map(cuota -> cuota.getOperacion().getIdOperacion())
                .distinct()
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<CuotaPorCobrar> listarCuotasPorCobrar(LocalDate fecha) {
        return cuotasExigibles(fecha).stream()
                .map(cuota -> {
                    CuotaOperacion datos = convertir(cuota);
                    Operacion operacion = cuota.getOperacion();
                    return new CuotaPorCobrar(operacion.getIdOperacion(), operacion.getNumeroOperacion(), operacion.getCedulaCliente(),
                            operacion.getCuentaDestino(), cuota.getNumeroCuota(), cuota.getFechaVencimiento(), datos.totalPendiente());
                })
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<DatosOperacion> listarQueDevengan(LocalDate fecha) {
        return operacionRepository.findByEstadoCarteraInAndFechaDesembolsoBeforeOrderByIdOperacion(ESTADOS_QUE_DEVENGAN, fecha).stream()
                .filter(operacion -> operacion.getSaldoCapital().signum() > 0)
                .map(this::convertir)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<CuotaQueVence> listarCuotasQueVencen(LocalDate fecha) {
        return cuotaRepository.findByFechaVencimientoAndEstadoCuotaNotAndOperacionEstadoCarteraIn(fecha, EstadoCuota.CANCELADA,
                        ESTADOS_QUE_DEVENGAN).stream()
                .map(cuota -> new CuotaQueVence(cuota.getOperacion().getIdOperacion(), cuota.getIdCuota(), cuota.getValorInteres(),
                        inicioPeriodo(cuota.getOperacion(), fecha), fecha))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public BigDecimal calcularInteresTranscurrido(Integer idOperacion, LocalDate fecha) {
        Operacion operacion = buscarOperacion(idOperacion);
        LocalDate desde = cuotaRepository
                .findFirstByOperacionIdOperacionAndFechaVencimientoLessThanEqualAndEstadoCuotaNotOrderByFechaVencimientoDesc(
                        idOperacion, fecha, EstadoCuota.CANCELADA)
                .map(Cuota::getFechaVencimiento)
                .orElse(operacion.getFechaDesembolso());
        return calculadoraAmortizacion.calcularInteresDias(operacion.getSaldoCapital(), operacion.getTasaNominal(),
                parametroService.obtenerValor(CodigoParametro.BASE_DIAS, fecha), calculadoraAmortizacion.contarDias(desde, fecha));
    }

    @Override
    @Transactional
    public DatosOperacion aplicarMontos(Integer idOperacion, List<AplicacionCuota> aplicaciones, LocalDate fecha, String usuario) {
        Operacion operacion = buscarOperacion(idOperacion);
        validarNoCancelada(operacion);
        BigDecimal capitalAplicado = aplicarEnCuotas(operacion, aplicaciones, fecha, usuario);
        operacion.setSaldoCapital(operacion.getSaldoCapital().subtract(capitalAplicado));
        auditar(operacion, usuario);
        actualizarEstadoTrasPago(operacion, fecha, usuario);
        return convertir(operacion);
    }

    @Override
    @Transactional
    public DatosOperacion recalcularPorAbono(Integer idOperacion, BigDecimal capitalAbonado, ModalidadAbono modalidad, LocalDate fecha,
            String usuario) {
        Operacion operacion = buscarOperacion(idOperacion);
        if (operacion.getEstadoCartera() != EstadoCartera.POR_VENCER) {
            throw new OperacionNoPermitidaException("Solo se puede abonar a capital una operación sin cuotas vencidas.");
        }
        List<Cuota> porVencer = cuotaRepository.findByOperacionIdOperacionAndEstadoCuotaInOrderByNumeroCuota(idOperacion, ESTADOS_PENDIENTES)
                .stream()
                .filter(cuota -> !cuota.getFechaVencimiento().isBefore(fecha))
                .toList();
        if (porVencer.isEmpty() || porVencer.stream().anyMatch(cuota -> cuota.getEstadoCuota() == EstadoCuota.PAGO_PARCIAL)) {
            throw new OperacionNoPermitidaException("La operación tiene cuotas con pagos anticipados; registre una cancelación anticipada.");
        }
        BigDecimal saldoNuevo = operacion.getSaldoCapital().subtract(capitalAbonado);
        BigDecimal interesPrimeraCuota = calculadoraAmortizacion.calcularInteresDias(saldoNuevo, operacion.getTasaNominal(),
                parametroService.obtenerValor(CodigoParametro.BASE_DIAS, fecha),
                calculadoraAmortizacion.contarDias(fecha, porVencer.getFirst().getFechaVencimiento()));
        List<CuotaVigente> vigentes = porVencer.stream()
                .map(cuota -> new CuotaVigente(cuota.getNumeroCuota(), cuota.getFechaVencimiento(), cuota.getValorCapital(), cuota.getValorInteres()))
                .toList();
        List<CuotaCalculada> recalculada = calculadoraAmortizacion.recalcularTabla(saldoNuevo, vigentes, interesPrimeraCuota,
                operacion.getSistemaAmortizacion(), modalidad, calculadoraAmortizacion.calcularTasaMensual(operacion.getTeaAsignada()),
                operacion.getSeguroMensual());
        OffsetDateTime ahora = OffsetDateTime.now();
        for (int posicion = 0; posicion < porVencer.size(); posicion++) {
            Cuota cuota = porVencer.get(posicion);
            if (posicion < recalculada.size()) {
                CuotaCalculada calculada = recalculada.get(posicion);
                cuota.setValorCapital(calculada.capital());
                cuota.setValorInteres(calculada.interes());
                cuota.setSaldoCapitalPosterior(calculada.saldoPosterior());
            } else {
                cuota.setValorCapital(BigDecimal.ZERO);
                cuota.setValorInteres(BigDecimal.ZERO);
                cuota.setValorSeguro(BigDecimal.ZERO);
                cuota.setSaldoCapitalPosterior(BigDecimal.ZERO);
                cuota.setEstadoCuota(EstadoCuota.CANCELADA);
            }
            cuota.setUsuarioModificacion(usuario);
            cuota.setFechaModificacion(ahora);
        }
        operacion.setSaldoCapital(saldoNuevo);
        auditar(operacion, usuario);
        registrarCambio(operacion, operacion.getEstadoCartera(), operacion.getEstadoCartera(), "RECALCULO_" + modalidad.name(), fecha, usuario);
        return convertir(operacion);
    }

    @Override
    @Transactional
    public DatosOperacion liquidar(Integer idOperacion, List<AplicacionCuota> aplicacionesVencidas, LocalDate fecha, String usuario) {
        Operacion operacion = buscarOperacion(idOperacion);
        validarNoCancelada(operacion);
        aplicarEnCuotas(operacion, aplicacionesVencidas, fecha, usuario);
        OffsetDateTime ahora = OffsetDateTime.now();
        cuotaRepository.findByOperacionIdOperacionAndEstadoCuotaInOrderByNumeroCuota(idOperacion, ESTADOS_PENDIENTES).forEach(cuota -> {
            cuota.setEstadoCuota(EstadoCuota.CANCELADA);
            cuota.setUsuarioModificacion(usuario);
            cuota.setFechaModificacion(ahora);
        });
        operacion.setSaldoCapital(BigDecimal.ZERO);
        cancelar(operacion, "CANCELACION_ANTICIPADA", fecha, usuario);
        return convertir(operacion);
    }

    @Override
    @Transactional
    public DatosOperacion registrarMora(Integer idOperacion, Integer diasMora, List<MoraCuota> moras, LocalDate fecha, String usuario) {
        Operacion operacion = buscarOperacion(idOperacion);
        validarNoCancelada(operacion);
        if (operacion.getFechaUltimaMora() != null && !fecha.isAfter(operacion.getFechaUltimaMora())) {
            return convertir(operacion);
        }
        Map<Integer, Cuota> cuotas = cuotaRepository.findByOperacionIdOperacionOrderByNumeroCuota(idOperacion).stream()
                .collect(Collectors.toMap(Cuota::getNumeroCuota, Function.identity()));
        OffsetDateTime ahora = OffsetDateTime.now();
        for (MoraCuota mora : moras) {
            Cuota cuota = cuotas.get(mora.numeroCuota());
            if (cuota == null) {
                throw new OperacionNoPermitidaException("La cuota " + mora.numeroCuota() + " no existe en la operación.");
            }
            BigDecimal moraAcumulada = mora.moraAcumulada().setScale(2, RoundingMode.HALF_UP);
            if (moraAcumulada.compareTo(cuota.getMoraPagada()) < 0) {
                throw new OperacionNoPermitidaException("La mora de la cuota " + mora.numeroCuota() + " no puede ser menor a la ya pagada.");
            }
            cuota.setMoraAcumulada(moraAcumulada);
            cuota.setUsuarioModificacion(usuario);
            cuota.setFechaModificacion(ahora);
        }
        operacion.setDiasMora(diasMora);
        operacion.setFechaUltimaMora(fecha);
        auditar(operacion, usuario);
        if (diasMora > 0 && operacion.getEstadoCartera() == EstadoCartera.POR_VENCER) {
            registrarCambio(operacion, EstadoCartera.POR_VENCER, EstadoCartera.VENCIDA, "MORA", fecha, usuario);
            operacion.setEstadoCartera(EstadoCartera.VENCIDA);
        }
        return convertir(operacion);
    }

    @Override
    @Transactional
    public CambioEstado cambiarEstado(Integer idOperacion, EstadoCartera estadoCartera, String motivo, LocalDate fecha, String usuario) {
        Operacion operacion = buscarOperacion(idOperacion);
        validarNoCancelada(operacion);
        if (estadoCartera == EstadoCartera.CANCELADA) {
            throw new OperacionNoPermitidaException("Una operación solo se cancela con el pago total de su deuda.");
        }
        EstadoCartera anterior = operacion.getEstadoCartera();
        if (anterior == EstadoCartera.CASTIGADA && estadoCartera != EstadoCartera.CASTIGADA) {
            throw new OperacionNoPermitidaException("Una operación castigada no vuelve a otro estado hasta su recuperación total.");
        }
        if (anterior != estadoCartera) {
            operacion.setEstadoCartera(estadoCartera);
            if (estadoCartera == EstadoCartera.CASTIGADA) {
                operacion.setFechaCastigo(fecha);
                operacion.setMontoCastigado(operacion.getSaldoCapital());
            }
            auditar(operacion, usuario);
            registrarCambio(operacion, anterior, estadoCartera, motivo, fecha, usuario);
        }
        return new CambioEstado(idOperacion, anterior, estadoCartera);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CorteCartera> obtenerCorte() {
        return operacionRepository.obtenerCorte();
    }

    @Override
    @Transactional(readOnly = true)
    public MoraCliente consultarMoraCliente(String cedulaCliente) {
        if (cedulaCliente == null || cedulaCliente.isBlank()) {
            throw new IllegalArgumentException("La cédula del cliente es obligatoria.");
        }
        int diasMoraMaximo = operacionRepository.obtenerDiasMoraMaximo(cedulaCliente.strip()).orElse(0);
        return new MoraCliente(diasMoraMaximo > 0, diasMoraMaximo);
    }

    private BigDecimal aplicarEnCuotas(Operacion operacion, List<AplicacionCuota> aplicaciones, LocalDate fecha, String usuario) {
        Map<Integer, Cuota> cuotas = cuotaRepository.findByOperacionIdOperacionOrderByNumeroCuota(operacion.getIdOperacion()).stream()
                .collect(Collectors.toMap(Cuota::getIdCuota, Function.identity()));
        OffsetDateTime ahora = OffsetDateTime.now();
        BigDecimal capitalAplicado = BigDecimal.ZERO;
        for (AplicacionCuota aplicacion : aplicaciones) {
            Cuota cuota = cuotas.get(aplicacion.idCuota());
            if (cuota == null || !ESTADOS_PENDIENTES.contains(cuota.getEstadoCuota())) {
                throw new OperacionNoPermitidaException("La cuota " + aplicacion.numeroCuota() + " no admite pagos.");
            }
            cuota.setSeguroPagado(cuota.getSeguroPagado().add(aplicacion.seguro()));
            cuota.setMoraPagada(cuota.getMoraPagada().add(aplicacion.mora()));
            cuota.setInteresPagado(cuota.getInteresPagado().add(aplicacion.interes()));
            cuota.setCapitalPagado(cuota.getCapitalPagado().add(aplicacion.capital()));
            boolean pagada = convertir(cuota).totalPendiente().signum() == 0;
            cuota.setEstadoCuota(pagada ? EstadoCuota.PAGADA : EstadoCuota.PAGO_PARCIAL);
            cuota.setFechaPagoCompleto(pagada ? fecha : null);
            cuota.setUsuarioModificacion(usuario);
            cuota.setFechaModificacion(ahora);
            capitalAplicado = capitalAplicado.add(aplicacion.capital());
        }
        return capitalAplicado;
    }

    private void actualizarEstadoTrasPago(Operacion operacion, LocalDate fecha, String usuario) {
        List<Cuota> pendientes = cuotaRepository.findByOperacionIdOperacionAndEstadoCuotaInOrderByNumeroCuota(operacion.getIdOperacion(),
                ESTADOS_PENDIENTES);
        if (pendientes.isEmpty()) {
            cancelar(operacion, "PAGO_TOTAL", fecha, usuario);
            return;
        }
        boolean sinVencidas = pendientes.stream().noneMatch(cuota -> cuota.getFechaVencimiento().isBefore(fecha));
        EstadoCartera estado = operacion.getEstadoCartera();
        if (sinVencidas && (estado == EstadoCartera.VENCIDA || estado == EstadoCartera.EN_LITIGIO)) {
            operacion.setDiasMora(0);
            operacion.setEstadoCartera(EstadoCartera.POR_VENCER);
            registrarCambio(operacion, estado, EstadoCartera.POR_VENCER, "PUESTA_AL_DIA", fecha, usuario);
        }
    }

    @Override
    @Transactional
    public DatosOperacion reestructurar(Integer idOperacion, int plazoRestante, int graciaMeses, String motivo, LocalDate fecha,
            String usuario) {
        Operacion operacion = buscarOperacion(idOperacion);
        validarNoCancelada(operacion);
        if (operacion.getEstadoCartera() == EstadoCartera.CASTIGADA) {
            throw new OperacionNoPermitidaException("No se puede reestructurar una operación castigada.");
        }
        if (graciaMeses < 0 || graciaMeses > MAXIMO_GRACIA_MESES) {
            throw new OperacionNoPermitidaException("La gracia parcial debe estar entre 0 y " + MAXIMO_GRACIA_MESES + " meses.");
        }
        if (plazoRestante < 1) {
            throw new OperacionNoPermitidaException("El plazo nuevo debe tener al menos una cuota.");
        }
        List<Cuota> cuotas = cuotaRepository.findByOperacionIdOperacionOrderByNumeroCuota(idOperacion);
        long pagadas = cuotas.stream().filter(cuota -> cuota.getEstadoCuota() == EstadoCuota.PAGADA).count();
        int plazoTotal = (int) pagadas + graciaMeses + plazoRestante;
        if (plazoTotal < 6 || plazoTotal > 60) {
            throw new OperacionNoPermitidaException("El plazo total de la operación debe quedar entre 6 y 60 meses (quedaría en "
                    + plazoTotal + ").");
        }
        BigDecimal capitalAnterior = operacion.getSaldoCapital();
        CargosVencidos cargos = cargosVencidos(cuotas, fecha);
        BigDecimal capitalNuevo = capitalAnterior.add(cargos.total());
        int ultimoNumero = anularPendientes(cuotas, usuario);
        BigDecimal tasaMensual = calculadoraAmortizacion.calcularTasaMensual(operacion.getTeaAsignada());
        OffsetDateTime ahora = OffsetDateTime.now();
        List<Cuota> nuevas = new ArrayList<>();
        for (int mes = 1; mes <= graciaMeses; mes++) {
            BigDecimal interes = capitalNuevo.multiply(tasaMensual).setScale(2, RoundingMode.HALF_UP);
            nuevas.add(crearCuota(operacion, new CuotaCalculada(ultimoNumero + mes, fecha.plusMonths(mes), BigDecimal.ZERO, interes,
                    operacion.getSeguroMensual(), capitalNuevo), usuario, ahora));
        }
        int desplazamiento = ultimoNumero + graciaMeses;
        for (CuotaCalculada calculada : calculadoraAmortizacion.generarTabla(capitalNuevo, plazoRestante, operacion.getSistemaAmortizacion(),
                tasaMensual, operacion.getSeguroMensual(), fecha.plusMonths(graciaMeses))) {
            nuevas.add(crearCuota(operacion, new CuotaCalculada(desplazamiento + calculada.numeroCuota(), calculada.fechaVencimiento(),
                    calculada.capital(), calculada.interes(), calculada.seguro(), calculada.saldoPosterior()), usuario, ahora));
        }
        cuotaRepository.saveAll(nuevas);
        EstadoCartera anterior = operacion.getEstadoCartera();
        operacion.setSaldoCapital(capitalNuevo);
        operacion.setPlazoMeses(plazoTotal);
        operacion.setDiasMora(0);
        operacion.setEstadoCartera(EstadoCartera.POR_VENCER);
        auditar(operacion, usuario);
        registrarCambio(operacion, anterior, EstadoCartera.POR_VENCER, "REESTRUCTURACION", fecha, usuario);
        registrarSolucionContable("REE-" + operacion.getNumeroOperacion() + "-" + (ultimoNumero + 1), "Reestructuración", operacion,
                anterior, capitalAnterior, cargos, fecha, usuario);
        return convertir(operacion);
    }

    @Override
    @Transactional
    public DatosOperacion refinanciar(Integer idOperacionOriginal, int plazoMeses, LocalDate fecha, String usuario) {
        int idSolicitudNueva = BASE_SOLICITUD_REFINANCIAMIENTO + idOperacionOriginal;
        Optional<Operacion> yaRefinanciada = operacionRepository.findByIdSolicitud(idSolicitudNueva);
        if (yaRefinanciada.isPresent()) {
            return convertir(yaRefinanciada.get());
        }
        Operacion original = buscarOperacion(idOperacionOriginal);
        validarNoCancelada(original);
        if (original.getEstadoCartera() == EstadoCartera.CASTIGADA) {
            throw new OperacionNoPermitidaException("No se puede refinanciar una operación castigada.");
        }
        if (plazoMeses < 6 || plazoMeses > 60) {
            throw new OperacionNoPermitidaException("El plazo del nuevo crédito debe estar entre 6 y 60 meses.");
        }
        List<Cuota> cuotas = cuotaRepository.findByOperacionIdOperacionOrderByNumeroCuota(idOperacionOriginal);
        EstadoCartera estadoAnterior = original.getEstadoCartera();
        BigDecimal capitalAnterior = original.getSaldoCapital();
        CargosVencidos cargos = cargosVencidos(cuotas, fecha);
        BigDecimal deuda = capitalAnterior.add(cargos.total()).setScale(2, RoundingMode.HALF_UP);
        if (deuda.signum() <= 0) {
            throw new OperacionNoPermitidaException("La operación no tiene deuda pendiente para refinanciar.");
        }
        anularPendientes(cuotas, usuario);
        original.setSaldoCapital(BigDecimal.ZERO);
        cancelar(original, "REFINANCIAMIENTO", fecha, usuario);
        OperacionNueva nueva = new OperacionNueva(idSolicitudNueva, UUID.nameUUIDFromBytes(("REFINANCIAMIENTO-" + idOperacionOriginal)
                .getBytes(StandardCharsets.UTF_8)), original.getIdCliente(), original.getCedulaCliente(), original.getCuentaDestino(),
                deuda, plazoMeses, original.getSistemaAmortizacion(), original.getTeaAsignada(), original.getFactorSeguro(),
                BigDecimal.ZERO, fecha);
        registroAutorizacion.registrar(nueva, usuario);
        DatosOperacion creada = crear(nueva, usuario);
        registrarSolucionContable("REF-" + original.getNumeroOperacion(), "Refinanciamiento", original, estadoAnterior, capitalAnterior,
                cargos, fecha, usuario);
        return creada;
    }

    private void registrarSolucionContable(String clave, String descripcion, Operacion operacion, EstadoCartera estadoAnterior,
            BigDecimal capitalAnterior, CargosVencidos cargos, LocalDate fecha, String usuario) {
        if (estadoAnterior == EstadoCartera.POR_VENCER && cargos.total().signum() == 0) {
            return;
        }
        registroContableService.registrarSolucionSalud(new SolucionSaludContable(clave, operacion.getIdOperacion(),
                operacion.getNumeroOperacion(), fecha, descripcion, estadoAnterior.name(), capitalAnterior, cargos.interes(), cargos.mora(),
                cargos.seguro(), usuario));
    }

    private CargosVencidos cargosVencidos(List<Cuota> cuotas, LocalDate fecha) {
        return cuotas.stream()
                .filter(cuota -> ESTADOS_PENDIENTES.contains(cuota.getEstadoCuota()) && cuota.getFechaVencimiento().isBefore(fecha))
                .map(cuota -> new CargosVencidos(cuota.getValorInteres().subtract(cuota.getInteresPagado()),
                        cuota.getMoraAcumulada().setScale(2, RoundingMode.DOWN).subtract(cuota.getMoraPagada()).max(BigDecimal.ZERO),
                        cuota.getValorSeguro().subtract(cuota.getSeguroPagado())))
                .reduce(CargosVencidos.NINGUNO, CargosVencidos::sumar);
    }

    private int anularPendientes(List<Cuota> cuotas, String usuario) {
        OffsetDateTime ahora = OffsetDateTime.now();
        int ultimo = 0;
        for (Cuota cuota : cuotas) {
            ultimo = Math.max(ultimo, cuota.getNumeroCuota());
            if (ESTADOS_PENDIENTES.contains(cuota.getEstadoCuota())) {
                cuota.setEstadoCuota(EstadoCuota.CANCELADA);
                cuota.setUsuarioModificacion(usuario);
                cuota.setFechaModificacion(ahora);
            }
        }
        return ultimo;
    }

    private void cancelar(Operacion operacion, String motivo, LocalDate fecha, String usuario) {
        EstadoCartera anterior = operacion.getEstadoCartera();
        operacion.setEstadoCartera(EstadoCartera.CANCELADA);
        operacion.setDiasMora(0);
        operacion.setFechaCancelacion(fecha);
        auditar(operacion, usuario);
        registrarCambio(operacion, anterior, EstadoCartera.CANCELADA, motivo, fecha, usuario);
    }

    private void validarNoCancelada(Operacion operacion) {
        if (operacion.getEstadoCartera() == EstadoCartera.CANCELADA) {
            throw new OperacionNoPermitidaException("La operación " + operacion.getNumeroOperacion() + " ya está cancelada.");
        }
    }

    private List<Cuota> cuotasExigibles(LocalDate fecha) {
        return cuotaRepository.findByEstadoCuotaInAndFechaVencimientoLessThanEqualAndOperacionEstadoCarteraInOrderByOperacionIdOperacionAscNumeroCuotaAsc(
                ESTADOS_PENDIENTES, fecha, ESTADOS_VIGENTES);
    }

    private LocalDate inicioPeriodo(Operacion operacion, LocalDate fecha) {
        return cuotaRepository.findFirstByOperacionIdOperacionAndFechaVencimientoBeforeAndEstadoCuotaNotOrderByFechaVencimientoDesc(
                        operacion.getIdOperacion(), fecha, EstadoCuota.CANCELADA)
                .map(Cuota::getFechaVencimiento)
                .orElse(operacion.getFechaDesembolso());
    }

    private Operacion buscarOperacion(Integer idOperacion) {
        return operacionRepository.findById(idOperacion)
                .orElseThrow(() -> new OperacionNoEncontradaException("No existe la operación con id " + idOperacion + "."));
    }

    private Operacion buscarPorNumero(String numeroOperacion) {
        return operacionRepository.findByNumeroOperacion(numeroOperacion)
                .orElseThrow(() -> new OperacionNoEncontradaException("No existe la operación " + numeroOperacion + "."));
    }

    private Cuota crearCuota(Operacion operacion, CuotaCalculada calculada, String usuario, OffsetDateTime ahora) {
        Cuota cuota = new Cuota();
        cuota.setOperacion(operacion);
        cuota.setNumeroCuota(calculada.numeroCuota());
        cuota.setFechaVencimiento(calculada.fechaVencimiento());
        cuota.setValorCapital(calculada.capital());
        cuota.setValorInteres(calculada.interes());
        cuota.setValorSeguro(calculada.seguro());
        cuota.setMoraAcumulada(BigDecimal.ZERO);
        cuota.setCapitalPagado(BigDecimal.ZERO);
        cuota.setInteresPagado(BigDecimal.ZERO);
        cuota.setSeguroPagado(BigDecimal.ZERO);
        cuota.setMoraPagada(BigDecimal.ZERO);
        cuota.setEstadoCuota(EstadoCuota.PENDIENTE);
        cuota.setSaldoCapitalPosterior(calculada.saldoPosterior());
        cuota.setUsuarioCreacion(usuario);
        cuota.setFechaCreacion(ahora);
        return cuota;
    }

    private void registrarCambio(Operacion operacion, EstadoCartera anterior, EstadoCartera nuevo, String motivo, LocalDate fecha,
            String usuario) {
        OffsetDateTime ahora = OffsetDateTime.now();
        CambioEstadoOperacion cambio = new CambioEstadoOperacion();
        cambio.setOperacion(operacion);
        cambio.setEstadoAnterior(anterior == null ? null : anterior.name());
        cambio.setEstadoNuevo(nuevo.name());
        cambio.setIdMotivo(motivo);
        cambio.setFechaNegocio(fecha);
        cambio.setOcurridoEn(ahora);
        cambio.setUsuarioCreacion(usuario);
        cambio.setFechaCreacion(ahora);
        cambioEstadoOperacionRepository.save(cambio);
    }

    private void auditar(Operacion operacion, String usuario) {
        operacion.setUsuarioModificacion(usuario);
        operacion.setFechaModificacion(OffsetDateTime.now());
    }

    private DatosOperacion convertir(Operacion operacion) {
        return new DatosOperacion(operacion.getIdOperacion(), operacion.getNumeroOperacion(), operacion.getIdSolicitud(),
                operacion.getIdCliente(), operacion.getCedulaCliente(), operacion.getCuentaDestino(), operacion.getMontoAprobado(),
                operacion.getPlazoMeses(), operacion.getSistemaAmortizacion(), operacion.getTeaAsignada(), operacion.getTasaNominal(),
                operacion.getTasaMensual(), operacion.getSeguroMensual(), operacion.getContribucionSolca(), operacion.getMontoNeto(),
                operacion.getSaldoCapital(), operacion.getDiasMora(), operacion.getEstadoCartera(), operacion.getFechaDesembolso(),
                operacion.getFechaCancelacion(), operacion.getFechaCastigo());
    }

    private CuotaOperacion convertir(Cuota cuota) {
        return new CuotaOperacion(cuota.getIdCuota(), cuota.getOperacion().getIdOperacion(), cuota.getNumeroCuota(),
                cuota.getFechaVencimiento(), cuota.getValorCapital(), cuota.getValorInteres(), cuota.getValorSeguro(),
                cuota.getMoraAcumulada(), cuota.getCapitalPagado(), cuota.getInteresPagado(), cuota.getSeguroPagado(),
                cuota.getMoraPagada(), cuota.getEstadoCuota(), cuota.getSaldoCapitalPosterior(), cuota.getFechaPagoCompleto());
    }
}
