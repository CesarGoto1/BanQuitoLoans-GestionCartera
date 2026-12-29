package com.grupob.banquito.gestioncartera.pago.internal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.argThat;

import com.grupob.banquito.gestioncartera.fechanegocio.FechaNegocioService;
import com.grupob.banquito.gestioncartera.operacion.CuotaOperacion;
import com.grupob.banquito.gestioncartera.operacion.DatosOperacion;
import com.grupob.banquito.gestioncartera.operacion.EstadoCartera;
import com.grupob.banquito.gestioncartera.operacion.EstadoCuota;
import com.grupob.banquito.gestioncartera.operacion.OperacionService;
import com.grupob.banquito.gestioncartera.operacion.SistemaAmortizacion;
import com.grupob.banquito.gestioncartera.pago.OrigenPago;
import com.grupob.banquito.gestioncartera.pago.PagoNoPermitidoException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class CancelacionServiceImplTest {

    private static final LocalDate FECHA = LocalDate.of(2026, 12, 15);
    private static final String NUMERO = "OP-2026-000002";
    private static final String USUARIO = "1799999901";
    private static final UUID CLAVE = UUID.fromString("bbbbbbbb-0000-0000-0000-000000000001");

    private final OperacionService operacionService = mock(OperacionService.class);
    private final PagoRepository pagoRepository = mock(PagoRepository.class);
    private final DetallePagoRepository detallePagoRepository = mock(DetallePagoRepository.class);
    private final CancelacionAnticipadaRepository cancelacionAnticipadaRepository = mock(CancelacionAnticipadaRepository.class);
    private final RegistroPago registroPago = mock(RegistroPago.class);
    private final FechaNegocioService fechaNegocioService = mock(FechaNegocioService.class);
    private final CancelacionServiceImpl cancelacionService = new CancelacionServiceImpl(operacionService, pagoRepository,
            detallePagoRepository, cancelacionAnticipadaRepository, registroPago, fechaNegocioService);

    @BeforeEach
    void preparar() {
        when(pagoRepository.findByClaveIdempotencia(any())).thenReturn(Optional.empty());
        when(fechaNegocioService.obtenerFechaActual()).thenReturn(FECHA);
        when(operacionService.calcularInteresTranscurrido(2, FECHA)).thenReturn(new BigDecimal("65.02"));
        when(operacionService.listarCuotasVencidas(2, FECHA)).thenReturn(List.of(cuotaVencida()));
    }

    @Test
    void consultarCalculaElValorDeCancelacion() {
        when(operacionService.obtenerPorNumero(NUMERO)).thenReturn(operacion(EstadoCartera.VENCIDA));
        RespuestaLiquidacion liquidacion = cancelacionService.consultar(NUMERO);
        assertThat(liquidacion.capitalInsoluto()).isEqualByComparingTo("10000.00");
        assertThat(liquidacion.interesDevengado()).isEqualByComparingTo("65.02");
        assertThat(liquidacion.seguroVencido()).isEqualByComparingTo("6.00");
        assertThat(liquidacion.interesVencido()).isEqualByComparingTo("130.03");
        assertThat(liquidacion.moraVencida()).isEqualByComparingTo("0.00");
        assertThat(liquidacion.valorCancelacion()).isEqualByComparingTo("10201.05");
    }

    @Test
    void consultarRechazaOperacionYaCancelada() {
        when(operacionService.obtenerPorNumero(NUMERO)).thenReturn(operacion(EstadoCartera.CANCELADA));
        assertThatThrownBy(() -> cancelacionService.consultar(NUMERO))
                .isInstanceOf(PagoNoPermitidoException.class)
                .hasMessageContaining("ya está cancelada");
    }

    @Test
    void cancelarRechazaValorQueNoCoincide() {
        when(operacionService.obtenerPorNumero(NUMERO)).thenReturn(operacion(EstadoCartera.VENCIDA));
        assertThatThrownBy(() -> cancelacionService.cancelar(NUMERO, peticion("10200.00"), USUARIO))
                .isInstanceOf(PagoNoPermitidoException.class)
                .hasMessageContaining("10201.05");
        verify(operacionService, never()).liquidar(any(), anyList(), any(), any());
        verify(cancelacionAnticipadaRepository, never()).save(any());
    }

    @Test
    void cancelarLiquidaLaOperacionYRegistraElPago() {
        Pago pago = new Pago();
        when(operacionService.obtenerPorNumero(NUMERO)).thenReturn(operacion(EstadoCartera.VENCIDA));
        when(registroPago.guardar(argThat(operacion -> operacion.idOperacion() == 2), isNull(), eq("CAN-" + CLAVE), eq(OrigenPago.CANCELACION_ANTICIPADA), any(), any(), eq(FECHA),
                anyBoolean(), anyList(), eq(USUARIO))).thenReturn(pago);
        RespuestaCancelacion respuesta = cancelacionService.cancelar(NUMERO, peticion("10201.05"), USUARIO);
        assertThat(respuesta.liquidacion().valorCancelacion()).isEqualByComparingTo("10201.05");
        verify(operacionService).liquidar(eq(2), anyList(), eq(FECHA), eq(USUARIO));
        verify(cancelacionAnticipadaRepository).save(any(CancelacionAnticipada.class));
        verify(registroPago).convertir(pago, false);
    }

    @Test
    void cancelarRepetidoNoVuelveALiquidar() {
        Pago pago = new Pago();
        pago.setIdPago(10);
        pago.setIdOperacion(2);
        pago.setMontoRecibido(new BigDecimal("10201.05"));
        pago.setFechaPago(FECHA);
        when(operacionService.obtenerPorNumero(NUMERO)).thenReturn(operacion(EstadoCartera.CANCELADA));
        when(pagoRepository.findByClaveIdempotencia("CAN-" + CLAVE)).thenReturn(Optional.of(pago));
        when(detallePagoRepository.findByPagoIdPagoOrderByIdDetallePago(10)).thenReturn(List.of(
                detalle(1, "6.00", "130.03", "775.41"), detalle(null, "0.00", "65.02", "9224.59")));
        RespuestaCancelacion respuesta = cancelacionService.cancelar(NUMERO, peticion("10201.05"), USUARIO);
        assertThat(respuesta.liquidacion().capitalInsoluto()).isEqualByComparingTo("10000.00");
        assertThat(respuesta.liquidacion().interesDevengado()).isEqualByComparingTo("65.02");
        assertThat(respuesta.liquidacion().interesVencido()).isEqualByComparingTo("130.03");
        assertThat(respuesta.liquidacion().valorCancelacion()).isEqualByComparingTo("10201.05");
        verify(registroPago).convertir(pago, true);
        verify(operacionService, never()).liquidar(any(), anyList(), any(), any());
        verify(cancelacionAnticipadaRepository, never()).save(any());
    }

    @Test
    void cancelarRechazaClaveUsadaEnOtraOperacion() {
        Pago pago = new Pago();
        pago.setIdOperacion(1);
        when(operacionService.obtenerPorNumero(NUMERO)).thenReturn(operacion(EstadoCartera.VENCIDA));
        when(pagoRepository.findByClaveIdempotencia("CAN-" + CLAVE)).thenReturn(Optional.of(pago));
        assertThatThrownBy(() -> cancelacionService.cancelar(NUMERO, peticion("10201.05"), USUARIO))
                .isInstanceOf(PagoNoPermitidoException.class)
                .hasMessageContaining("otra operación");
    }

    @Test
    void cancelarRechazaOperacionYaCancelada() {
        when(operacionService.obtenerPorNumero(NUMERO)).thenReturn(operacion(EstadoCartera.CANCELADA));
        assertThatThrownBy(() -> cancelacionService.cancelar(NUMERO, peticion("10201.05"), USUARIO))
                .isInstanceOf(PagoNoPermitidoException.class)
                .hasMessageContaining("ya está cancelada");
        verify(operacionService, never()).liquidar(any(), anyList(), any(), any());
    }

    private static DatosOperacion operacion(EstadoCartera estado) {
        return new DatosOperacion(2, NUMERO, 2, 2, "1721001400", "2200000002", new BigDecimal("10000.00"), 12,
                SistemaAmortizacion.FRANCES, new BigDecimal("0.1677"), new BigDecimal("15.6042"), new BigDecimal("1.3003"),
                new BigDecimal("6.00"), new BigDecimal("50.00"), new BigDecimal("9950.00"), new BigDecimal("10000.00"), 15, estado,
                LocalDate.of(2026, 10, 31), null, null);
    }

    private static CuotaOperacion cuotaVencida() {
        return new CuotaOperacion(1, 2, 1, LocalDate.of(2026, 11, 30), new BigDecimal("775.41"), new BigDecimal("130.03"),
                new BigDecimal("6.00"), BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO,
                EstadoCuota.PENDIENTE, null, null);
    }

    private static DetallePago detalle(Integer idCuota, String seguro, String interes, String capital) {
        DetallePago detalle = new DetallePago();
        detalle.setIdCuota(idCuota);
        detalle.setAplicadoSeguro(new BigDecimal(seguro));
        detalle.setAplicadoMora(BigDecimal.ZERO);
        detalle.setAplicadoInteres(new BigDecimal(interes));
        detalle.setAplicadoCapital(new BigDecimal(capital));
        return detalle;
    }

    private PeticionCancelarOperacion peticion(String valor) {
        return new PeticionCancelarOperacion(CLAVE, new BigDecimal(valor));
    }
}
