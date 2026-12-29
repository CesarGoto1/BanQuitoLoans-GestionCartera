package com.grupob.banquito.gestioncartera.desembolso.internal;

import com.grupob.banquito.gestioncartera.contabilidad.DesembolsoContable;
import com.grupob.banquito.gestioncartera.contabilidad.RegistroContableService;
import com.grupob.banquito.gestioncartera.desembolso.DesembolsoService;
import com.grupob.banquito.gestioncartera.desembolso.IntegracionNoDisponibleException;
import com.grupob.banquito.gestioncartera.desembolso.ResultadoDesembolso;
import com.grupob.banquito.gestioncartera.desembolso.SolicitudNoDisponibleException;
import com.grupob.banquito.gestioncartera.fechanegocio.FechaNegocioService;
import com.grupob.banquito.gestioncartera.operacion.DatosOperacion;
import com.grupob.banquito.gestioncartera.operacion.OperacionNueva;
import com.grupob.banquito.gestioncartera.operacion.OperacionService;
import com.grupob.banquito.gestioncartera.parametro.CodigoParametro;
import com.grupob.banquito.gestioncartera.parametro.ParametroService;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DesembolsoServiceImpl implements DesembolsoService {

    private static final String VERSION_INSTRUCCION = "1.0";
    private static final String PREFIJO_CLAVE = "DES-";
    private static final String RESULTADO_APROBADA = "APROBADA";
    private static final int VERSION_SOLICITUD = 0;

    private final OperacionService operacionService;
    private final InstruccionDesembolsoRepository instruccionDesembolsoRepository;
    private final ConsultaSolicitudAprobada consultaSolicitudAprobada;
    private final AcreditacionCuentas acreditacionCuentas;
    private final ParametroService parametroService;
    private final FechaNegocioService fechaNegocioService;
    private final AutorizacionRecibidaRepository autorizacionRecibidaRepository;
    private final RegistroContableService registroContableService;
    private final AvisoDesembolsoOriginacion avisoDesembolsoOriginacion;

    public DesembolsoServiceImpl(OperacionService operacionService, InstruccionDesembolsoRepository instruccionDesembolsoRepository,
            ConsultaSolicitudAprobada consultaSolicitudAprobada, AcreditacionCuentas acreditacionCuentas,
            ParametroService parametroService, FechaNegocioService fechaNegocioService,
            AutorizacionRecibidaRepository autorizacionRecibidaRepository, RegistroContableService registroContableService,
            AvisoDesembolsoOriginacion avisoDesembolsoOriginacion) {
        this.operacionService = operacionService;
        this.instruccionDesembolsoRepository = instruccionDesembolsoRepository;
        this.consultaSolicitudAprobada = consultaSolicitudAprobada;
        this.acreditacionCuentas = acreditacionCuentas;
        this.parametroService = parametroService;
        this.fechaNegocioService = fechaNegocioService;
        this.autorizacionRecibidaRepository = autorizacionRecibidaRepository;
        this.registroContableService = registroContableService;
        this.avisoDesembolsoOriginacion = avisoDesembolsoOriginacion;
    }

    @Override
    @Transactional
    public ResultadoDesembolso desembolsar(Integer idSolicitud, String usuario) {
        Optional<DatosOperacion> existente = operacionService.buscarPorSolicitud(idSolicitud);
        if (existente.isPresent()) {
            DatosOperacion operacion = existente.get();
            InstruccionDesembolso instruccion = instruccionDesembolsoRepository.findByIdOperacion(operacion.idOperacion())
                    .orElseThrow(() -> new SolicitudNoDisponibleException("La operación " + operacion.numeroOperacion()
                            + " no tiene instrucción de desembolso."));
            contabilizar(operacion, usuario);
            avisoDesembolsoOriginacion.registrarDesembolso(idSolicitud, operacion.numeroOperacion(), usuario);
            return convertir(operacion, instruccion, true);
        }
        SolicitudAprobada solicitud = consultaSolicitudAprobada.obtener(idSolicitud);
        String cuentaDestino = acreditacionCuentas.obtenerCuentaPrincipal(solicitud.cedulaCliente(), usuario);
        LocalDate fecha = fechaNegocioService.obtenerFechaActual();
        registrarAutorizacion(solicitud, usuario);
        DatosOperacion operacion = operacionService.crear(new OperacionNueva(solicitud.idSolicitud(), solicitud.uuidDecision(),
                solicitud.idCliente(), solicitud.cedulaCliente(), cuentaDestino, solicitud.montoAprobado(),
                solicitud.plazoMeses(), solicitud.sistemaAmortizacion(), solicitud.teaAsignada(),
                parametroService.obtenerValor(CodigoParametro.FACTOR_SEGURO, fecha),
                parametroService.obtenerValor(CodigoParametro.CONTRIBUCION_SOLCA, fecha), fecha, solicitud.uuidDictamenRiesgo()),
                usuario);
        OffsetDateTime ahora = OffsetDateTime.now();
        InstruccionDesembolso instruccion = new InstruccionDesembolso();
        instruccion.setIdOperacion(operacion.idOperacion());
        instruccion.setCuentaDestino(operacion.cuentaDestino());
        instruccion.setMontoNeto(operacion.montoNeto());
        instruccion.setEstado(EstadoInstruccion.PENDIENTE);
        instruccion.setEmitidoEn(ahora);
        instruccion.setUuidInstruccion(UUID.randomUUID());
        instruccion.setClaveIdempotencia(PREFIJO_CLAVE + idSolicitud);
        instruccion.setFechaNegocio(fecha);
        instruccion.setUsuarioCreacion(usuario);
        instruccion.setFechaCreacion(ahora);
        AcreditacionConfirmada confirmacion = acreditacionCuentas.acreditar(new OrdenAcreditacion(VERSION_INSTRUCCION,
                operacion.numeroOperacion(), operacion.cedulaCliente(), operacion.cuentaDestino(), operacion.montoAprobado(),
                operacion.contribucionSolca(), operacion.montoNeto(), fecha, instruccion.getClaveIdempotencia(),
                instruccion.getUuidInstruccion()), usuario);
        instruccion.setEstado(EstadoInstruccion.CONFIRMADA);
        instruccion.setConfirmadoEn(OffsetDateTime.now());
        instruccion.setUuidTransaccionCuentas(confirmacion.uuidTransaccion());
        instruccion.setReferenciaExterna(confirmacion.referencia());
        InstruccionDesembolso guardada = instruccionDesembolsoRepository.save(instruccion);
        contabilizar(operacion, usuario);
        avisarOriginacion(idSolicitud, operacion.numeroOperacion(), usuario);
        return convertir(operacion, guardada, false);
    }

    private void contabilizar(DatosOperacion operacion, String usuario) {
        registroContableService.registrarDesembolso(new DesembolsoContable(operacion.idOperacion(), operacion.numeroOperacion(),
                operacion.fechaDesembolso(), operacion.montoAprobado(), operacion.montoNeto(), operacion.contribucionSolca(), usuario));
    }

    private void avisarOriginacion(Integer idSolicitud, String numeroOperacion, String usuario) {
        try {
            avisoDesembolsoOriginacion.registrarDesembolso(idSolicitud, numeroOperacion, usuario);
        } catch (IntegracionNoDisponibleException excepcion) {
            return;
        }
    }

    private void registrarAutorizacion(SolicitudAprobada solicitud, String usuario) {
        if (autorizacionRecibidaRepository.existsByUuidDecision(solicitud.uuidDecision())) {
            return;
        }
        OffsetDateTime ahora = OffsetDateTime.now();
        AutorizacionRecibida autorizacion = new AutorizacionRecibida();
        autorizacion.setUuidDecision(solicitud.uuidDecision());
        autorizacion.setUuidDictamenRiesgo(solicitud.uuidDictamenRiesgo());
        autorizacion.setIdSolicitud(solicitud.idSolicitud());
        autorizacion.setVersionSolicitud(VERSION_SOLICITUD);
        autorizacion.setIdCliente(solicitud.idCliente());
        autorizacion.setCedulaCliente(solicitud.cedulaCliente());
        autorizacion.setMonto(solicitud.montoAprobado());
        autorizacion.setPlazoMeses(solicitud.plazoMeses());
        autorizacion.setSistemaAmortizacion(solicitud.sistemaAmortizacion());
        autorizacion.setTea(solicitud.teaAsignada());
        autorizacion.setResultado(RESULTADO_APROBADA);
        autorizacion.setVerificadoEn(ahora);
        autorizacion.setUsuarioCreacion(usuario);
        autorizacion.setFechaCreacion(ahora);
        autorizacionRecibidaRepository.saveAndFlush(autorizacion);
    }

    private ResultadoDesembolso convertir(DatosOperacion operacion, InstruccionDesembolso instruccion, boolean repetido) {
        return new ResultadoDesembolso(operacion.numeroOperacion(), operacion.idSolicitud(), operacion.cedulaCliente(),
                operacion.cuentaDestino(), operacion.montoAprobado(), operacion.seguroMensual(), operacion.contribucionSolca(),
                operacion.montoNeto(), operacion.fechaDesembolso(), instruccion.getEstado().name(), instruccion.getUuidInstruccion(),
                instruccion.getUuidTransaccionCuentas(), repetido);
    }
}
