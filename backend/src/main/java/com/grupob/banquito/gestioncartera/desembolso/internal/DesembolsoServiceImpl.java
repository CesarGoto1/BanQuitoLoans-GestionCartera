package com.grupob.banquito.gestioncartera.desembolso.internal;

import com.grupob.banquito.gestioncartera.desembolso.DesembolsoService;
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

    private final OperacionService operacionService;
    private final InstruccionDesembolsoRepository instruccionDesembolsoRepository;
    private final ConsultaSolicitudAprobada consultaSolicitudAprobada;
    private final AcreditacionCuentas acreditacionCuentas;
    private final ParametroService parametroService;
    private final FechaNegocioService fechaNegocioService;

    public DesembolsoServiceImpl(OperacionService operacionService, InstruccionDesembolsoRepository instruccionDesembolsoRepository,
            ConsultaSolicitudAprobada consultaSolicitudAprobada, AcreditacionCuentas acreditacionCuentas,
            ParametroService parametroService, FechaNegocioService fechaNegocioService) {
        this.operacionService = operacionService;
        this.instruccionDesembolsoRepository = instruccionDesembolsoRepository;
        this.consultaSolicitudAprobada = consultaSolicitudAprobada;
        this.acreditacionCuentas = acreditacionCuentas;
        this.parametroService = parametroService;
        this.fechaNegocioService = fechaNegocioService;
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
            return convertir(operacion, instruccion, true);
        }
        SolicitudAprobada solicitud = consultaSolicitudAprobada.obtener(idSolicitud);
        LocalDate fecha = fechaNegocioService.obtenerFechaActual();
        DatosOperacion operacion = operacionService.crear(new OperacionNueva(solicitud.idSolicitud(), solicitud.uuidDecision(),
                solicitud.idCliente(), solicitud.cedulaCliente(), solicitud.cuentaDestino(), solicitud.montoAprobado(),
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
                instruccion.getUuidInstruccion()));
        instruccion.setEstado(EstadoInstruccion.CONFIRMADA);
        instruccion.setConfirmadoEn(OffsetDateTime.now());
        instruccion.setUuidTransaccionCuentas(confirmacion.uuidTransaccion());
        instruccion.setReferenciaExterna(confirmacion.referencia());
        return convertir(operacion, instruccionDesembolsoRepository.save(instruccion), false);
    }

    private ResultadoDesembolso convertir(DatosOperacion operacion, InstruccionDesembolso instruccion, boolean repetido) {
        return new ResultadoDesembolso(operacion.numeroOperacion(), operacion.idSolicitud(), operacion.cedulaCliente(),
                operacion.cuentaDestino(), operacion.montoAprobado(), operacion.seguroMensual(), operacion.contribucionSolca(),
                operacion.montoNeto(), operacion.fechaDesembolso(), instruccion.getEstado().name(), instruccion.getUuidInstruccion(),
                instruccion.getUuidTransaccionCuentas(), repetido);
    }
}
