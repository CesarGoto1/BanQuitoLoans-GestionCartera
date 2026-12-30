package com.grupob.banquito.gestioncartera.pago.internal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.argThat;

import com.grupob.banquito.gestioncartera.operacion.DatosOperacion;
import com.grupob.banquito.gestioncartera.operacion.EstadoCartera;
import com.grupob.banquito.gestioncartera.operacion.OperacionService;
import com.grupob.banquito.gestioncartera.operacion.SistemaAmortizacion;
import com.grupob.banquito.gestioncartera.pago.OrigenPago;
import com.grupob.banquito.gestioncartera.pago.PagoNoPermitidoException;
import com.grupob.banquito.gestioncartera.pago.PagoRecibido;
import com.grupob.banquito.gestioncartera.pago.ResultadoPago;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class PagoServiceImplTest {

    private static final UUID COBRO = UUID.fromString("11111111-2222-3333-4444-555555555555");

    private final PagoRepository pagoRepository = mock(PagoRepository.class);
    private final OperacionService operacionService = mock(OperacionService.class);
    private final RegistroPago registroPago = mock(RegistroPago.class);
    private final PagoServiceImpl pagoService = new PagoServiceImpl(pagoRepository, operacionService, new PrelacionPago(), registroPago);

    @Test
    void cobroRepetidoConElMismoUuidNoCobraDosVeces() {
        Pago anterior = new Pago(7);
        anterior.setIdOperacion(1);
        ResultadoPago repetido = resultado(true);
        when(pagoRepository.findByClaveIdempotencia(COBRO.toString())).thenReturn(Optional.of(anterior));
        when(registroPago.convertir(anterior, true)).thenReturn(repetido);
        assertThat(pagoService.aplicarPago(pago(OrigenPago.DEBITO_AUTOMATICO)).repetido()).isTrue();
        verify(operacionService, never()).aplicarMontos(any(), anyList(), any(), any());
    }

    @Test
    void pagoSobreOperacionCastigadaSeRegistraComoRecuperacion() {
        when(pagoRepository.findByClaveIdempotencia(COBRO.toString())).thenReturn(Optional.empty());
        when(operacionService.obtener(1)).thenReturn(operacion(EstadoCartera.CASTIGADA));
        when(operacionService.listarCuotasPendientes(1)).thenReturn(List.of());
        pagoService.aplicarPago(pago(OrigenPago.RECAUDACION_BATCH));
        verify(registroPago).guardar(argThat(operacion -> operacion.idOperacion() == 1), eq(COBRO), eq(COBRO.toString()), eq(OrigenPago.RECAUDACION_BATCH), any(), any(), any(),
                eq(true), anyList(), eq("sistema"));
    }

    @Test
    void rechazaPagoSobreOperacionCancelada() {
        when(pagoRepository.findByClaveIdempotencia(COBRO.toString())).thenReturn(Optional.empty());
        when(operacionService.obtener(1)).thenReturn(operacion(EstadoCartera.CANCELADA));
        assertThatThrownBy(() -> pagoService.aplicarPago(pago(OrigenPago.DEBITO_AUTOMATICO)))
                .isInstanceOf(PagoNoPermitidoException.class);
        verify(registroPago, never()).guardar(any(), any(), any(), any(), any(), any(), any(), anyBoolean(), anyList(), any());
    }

    private PagoRecibido pago(OrigenPago origen) {
        return new PagoRecibido(COBRO, 1, new BigDecimal("914.77"), origen, LocalDate.of(2026, 12, 10), "sistema");
    }

    private ResultadoPago resultado(boolean repetido) {
        return new ResultadoPago(7, 1, OrigenPago.DEBITO_AUTOMATICO, new BigDecimal("914.77"), new BigDecimal("914.77"), BigDecimal.ZERO,
                LocalDate.of(2026, 12, 10), false, repetido, EstadoCartera.POR_VENCER, List.of());
    }

    static DatosOperacion operacion(EstadoCartera estado) {
        return new DatosOperacion(1, "OP-2026-000001", 1, 1, "1721001400", "2200000001", new BigDecimal("10000.00"), 12,
                SistemaAmortizacion.FRANCES, new BigDecimal("0.1677"), new BigDecimal("15.6042"), new BigDecimal("1.3003"),
                new BigDecimal("6.00"), new BigDecimal("50.00"), new BigDecimal("9950.00"), new BigDecimal("9224.59"), 0, estado,
                LocalDate.of(2026, 10, 31), null, null);
    }
}
