package com.grupob.banquito.gestioncartera.desembolso.internal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.doThrow;

import com.grupob.banquito.gestioncartera.contabilidad.ContabilidadNoDisponibleException;
import com.grupob.banquito.gestioncartera.contabilidad.DesembolsoContable;
import com.grupob.banquito.gestioncartera.contabilidad.RegistroContableService;
import com.grupob.banquito.gestioncartera.desembolso.IntegracionNoDisponibleException;
import com.grupob.banquito.gestioncartera.desembolso.ResultadoDesembolso;
import com.grupob.banquito.gestioncartera.desembolso.SolicitudNoDisponibleException;
import com.grupob.banquito.gestioncartera.fechanegocio.FechaNegocioService;
import com.grupob.banquito.gestioncartera.operacion.DatosOperacion;
import com.grupob.banquito.gestioncartera.operacion.EstadoCartera;
import com.grupob.banquito.gestioncartera.operacion.OperacionNueva;
import com.grupob.banquito.gestioncartera.operacion.OperacionService;
import com.grupob.banquito.gestioncartera.operacion.SistemaAmortizacion;
import com.grupob.banquito.gestioncartera.parametro.CodigoParametro;
import com.grupob.banquito.gestioncartera.parametro.ParametroService;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

class DesembolsoServiceImplTest {

    private static final LocalDate FECHA = LocalDate.of(2026, 10, 31);

    private final OperacionService operacionService = mock(OperacionService.class);
    private final InstruccionDesembolsoRepository instruccionRepository = mock(InstruccionDesembolsoRepository.class);
    private final ConsultaSolicitudAprobada consultaSolicitud = mock(ConsultaSolicitudAprobada.class);
    private final AcreditacionCuentas acreditacionCuentas = mock(AcreditacionCuentas.class);
    private final ParametroService parametroService = mock(ParametroService.class);
    private final FechaNegocioService fechaNegocioService = mock(FechaNegocioService.class);
    private final AutorizacionRecibidaRepository autorizacionRepository = mock(AutorizacionRecibidaRepository.class);
    private final RegistroContableService registroContable = mock(RegistroContableService.class);
    private final AvisoDesembolsoOriginacion avisoOriginacion = mock(AvisoDesembolsoOriginacion.class);
    private final DesembolsoServiceImpl desembolsoService = new DesembolsoServiceImpl(operacionService, instruccionRepository,
            consultaSolicitud, acreditacionCuentas, parametroService, fechaNegocioService, autorizacionRepository, registroContable,
            avisoOriginacion);

    @BeforeEach
    void preparar() {
        when(fechaNegocioService.obtenerFechaActual()).thenReturn(FECHA);
        when(parametroService.obtenerValor(CodigoParametro.FACTOR_SEGURO, FECHA)).thenReturn(new BigDecimal("0.0006"));
        when(parametroService.obtenerValor(CodigoParametro.CONTRIBUCION_SOLCA, FECHA)).thenReturn(new BigDecimal("0.0050"));
        when(consultaSolicitud.obtener(1)).thenReturn(new SolicitudAprobada(1, 1, "1721001400", new BigDecimal("10000.00"),
                12, new BigDecimal("0.1677"), SistemaAmortizacion.FRANCES, UUID.randomUUID(), UUID.randomUUID()));
        when(instruccionRepository.save(any())).thenAnswer(invocacion -> invocacion.getArgument(0));
        when(acreditacionCuentas.obtenerCuentaPrincipal("1721001400", "1799999901")).thenReturn("2200000001");
    }

    @Test
    void desembolsaConSeguroSolcaYMontoNetoDelEjemplo() {
        when(operacionService.buscarPorSolicitud(1)).thenReturn(Optional.empty());
        when(operacionService.crear(any(OperacionNueva.class), eq("1799999901"))).thenReturn(operacion());
        when(acreditacionCuentas.acreditar(any(), eq("1799999901"))).thenReturn(new AcreditacionConfirmada(UUID.randomUUID(), "REF-1"));
        ResultadoDesembolso resultado = desembolsoService.desembolsar(1, "1799999901");
        assertThat(resultado.seguroMensual()).isEqualByComparingTo("6.00");
        assertThat(resultado.contribucionSolca()).isEqualByComparingTo("50.00");
        assertThat(resultado.montoNeto()).isEqualByComparingTo("9950.00");
        assertThat(resultado.estadoInstruccion()).isEqualTo("CONFIRMADA");
        assertThat(resultado.repetido()).isFalse();
        ArgumentCaptor<OperacionNueva> nueva = ArgumentCaptor.forClass(OperacionNueva.class);
        verify(operacionService).crear(nueva.capture(), eq("1799999901"));
        assertThat(nueva.getValue().cuentaDestino()).isEqualTo("2200000001");
        ArgumentCaptor<OrdenAcreditacion> orden = ArgumentCaptor.forClass(OrdenAcreditacion.class);
        verify(acreditacionCuentas).acreditar(orden.capture(), eq("1799999901"));
        assertThat(orden.getValue().cuentaDestino()).isEqualTo("2200000001");
        ArgumentCaptor<AutorizacionRecibida> autorizacion = ArgumentCaptor.forClass(AutorizacionRecibida.class);
        verify(autorizacionRepository).saveAndFlush(autorizacion.capture());
        assertThat(autorizacion.getValue().getResultado()).isEqualTo("APROBADA");
        assertThat(autorizacion.getValue().getIdSolicitud()).isEqualTo(1);
        ArgumentCaptor<DesembolsoContable> asiento = ArgumentCaptor.forClass(DesembolsoContable.class);
        verify(registroContable).registrarDesembolso(asiento.capture());
        assertThat(asiento.getValue().montoAprobado()).isEqualByComparingTo("10000.00");
        assertThat(asiento.getValue().montoNeto()).isEqualByComparingTo("9950.00");
        assertThat(asiento.getValue().contribucionSolca()).isEqualByComparingTo("50.00");
        verify(avisoOriginacion).registrarDesembolso(1, "OP-2026-000001", "1799999901");
    }

    @Test
    void siOriginacionNoRespondeElDesembolsoIgualQuedaConfirmado() {
        when(operacionService.buscarPorSolicitud(1)).thenReturn(Optional.empty());
        when(operacionService.crear(any(OperacionNueva.class), any())).thenReturn(operacion());
        when(acreditacionCuentas.acreditar(any(), any())).thenReturn(new AcreditacionConfirmada(UUID.randomUUID(), "REF-1"));
        doThrow(new IntegracionNoDisponibleException("caído")).when(avisoOriginacion).registrarDesembolso(any(), any(), any());
        assertThat(desembolsoService.desembolsar(1, "1799999901").estadoInstruccion()).isEqualTo("CONFIRMADA");
    }

    @Test
    void siContabilidadFallaElDesembolsoNoSeCompleta() {
        when(operacionService.buscarPorSolicitud(1)).thenReturn(Optional.empty());
        when(operacionService.crear(any(OperacionNueva.class), any())).thenReturn(operacion());
        when(acreditacionCuentas.acreditar(any(), any())).thenReturn(new AcreditacionConfirmada(UUID.randomUUID(), "REF-1"));
        doThrow(new ContabilidadNoDisponibleException("caído")).when(registroContable).registrarDesembolso(any());
        assertThatThrownBy(() -> desembolsoService.desembolsar(1, "1799999901")).isInstanceOf(ContabilidadNoDisponibleException.class);
        verify(avisoOriginacion, never()).registrarDesembolso(any(), any(), any());
    }

    @Test
    void sinCuentaActivaNoCreaLaOperacion() {
        when(operacionService.buscarPorSolicitud(1)).thenReturn(Optional.empty());
        when(acreditacionCuentas.obtenerCuentaPrincipal("1721001400", "1799999901"))
                .thenThrow(new SolicitudNoDisponibleException("sin cuenta"));
        assertThatThrownBy(() -> desembolsoService.desembolsar(1, "1799999901")).isInstanceOf(SolicitudNoDisponibleException.class);
        verify(operacionService, never()).crear(any(), any());
    }

    @Test
    void desembolsoRepetidoDevuelveLaOperacionExistente() {
        InstruccionDesembolso instruccion = new InstruccionDesembolso(3);
        instruccion.setEstado(EstadoInstruccion.CONFIRMADA);
        when(operacionService.buscarPorSolicitud(1)).thenReturn(Optional.of(operacion()));
        when(instruccionRepository.findByIdOperacion(1)).thenReturn(Optional.of(instruccion));
        assertThat(desembolsoService.desembolsar(1, "1799999901").repetido()).isTrue();
        verify(acreditacionCuentas, never()).acreditar(any(), any());
        verify(registroContable).registrarDesembolso(any());
        verify(avisoOriginacion).registrarDesembolso(1, "OP-2026-000001", "1799999901");
    }

    @Test
    void siCuentasFallaNoGuardaLaInstruccion() {
        when(operacionService.buscarPorSolicitud(1)).thenReturn(Optional.empty());
        when(operacionService.crear(any(OperacionNueva.class), any())).thenReturn(operacion());
        when(acreditacionCuentas.acreditar(any(), any())).thenThrow(new IntegracionNoDisponibleException("caído"));
        assertThatThrownBy(() -> desembolsoService.desembolsar(1, "1799999901")).isInstanceOf(IntegracionNoDisponibleException.class);
        verify(instruccionRepository, never()).save(any());
    }

    private DatosOperacion operacion() {
        return new DatosOperacion(1, "OP-2026-000001", 1, 1, "1721001400", "2200000001", new BigDecimal("10000.00"), 12,
                SistemaAmortizacion.FRANCES, new BigDecimal("0.1677"), new BigDecimal("15.6042"), new BigDecimal("1.3003"),
                new BigDecimal("6.00"), new BigDecimal("50.00"), new BigDecimal("9950.00"), new BigDecimal("10000.00"), 0,
                EstadoCartera.POR_VENCER, FECHA, null, null);
    }
}
