package com.grupob.banquito.gestioncartera.pago.internal;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.grupob.banquito.gestioncartera.fechanegocio.FechaNegocioService;
import com.grupob.banquito.gestioncartera.operacion.CuotaOperacion;
import com.grupob.banquito.gestioncartera.operacion.EstadoCartera;
import com.grupob.banquito.gestioncartera.operacion.EstadoCuota;
import com.grupob.banquito.gestioncartera.operacion.ModalidadAbono;
import com.grupob.banquito.gestioncartera.operacion.OperacionService;
import com.grupob.banquito.gestioncartera.pago.OrigenPago;
import com.grupob.banquito.gestioncartera.pago.PagoNoPermitidoException;
import com.grupob.banquito.gestioncartera.pago.PagoRecibido;
import com.grupob.banquito.gestioncartera.pago.PagoService;
import com.grupob.banquito.gestioncartera.parametro.CodigoParametro;
import com.grupob.banquito.gestioncartera.parametro.ParametroService;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class AbonoServiceImplTest {

    private static final LocalDate FECHA = LocalDate.of(2026, 12, 15);

    private final OperacionService operacionService = mock(OperacionService.class);
    private final PagoService pagoService = mock(PagoService.class);
    private final PagoRepository pagoRepository = mock(PagoRepository.class);
    private final ParametroService parametroService = mock(ParametroService.class);
    private final FechaNegocioService fechaNegocioService = mock(FechaNegocioService.class);
    private final AbonoServiceImpl abonoService = new AbonoServiceImpl(operacionService, pagoService, pagoRepository,
            mock(AbonoExtraordinarioRepository.class), mock(RegistroPago.class), parametroService, fechaNegocioService);

    @BeforeEach
    void preparar() {
        when(pagoRepository.findByClaveIdempotencia(any())).thenReturn(Optional.empty());
        when(fechaNegocioService.obtenerFechaActual()).thenReturn(FECHA);
        when(parametroService.obtenerValor(CodigoParametro.ABONO_MINIMO, FECHA)).thenReturn(new BigDecimal("50.00"));
        when(operacionService.calcularInteresTranscurrido(1, FECHA)).thenReturn(new BigDecimal("59.98"));
    }

    @Test
    void rechazaAbonoMenorAlMinimo() {
        when(operacionService.obtenerPorNumero("OP-2026-000001")).thenReturn(PagoServiceImplTest.operacion(EstadoCartera.POR_VENCER));
        assertThatThrownBy(() -> abonoService.registrar("OP-2026-000001", peticion("40.00"), "1799999901"))
                .isInstanceOf(PagoNoPermitidoException.class)
                .hasMessageContaining("50.00");
    }

    @Test
    void rechazaAbonoQueNoSuperaElInteresDevengado() {
        when(operacionService.obtenerPorNumero("OP-2026-000001")).thenReturn(PagoServiceImplTest.operacion(EstadoCartera.POR_VENCER));
        assertThatThrownBy(() -> abonoService.registrar("OP-2026-000001", peticion("55.00"), "1799999901"))
                .isInstanceOf(PagoNoPermitidoException.class)
                .hasMessageContaining("interés devengado");
    }

    @Test
    void conCuotasVencidasAplicaPrelacionSinRecalcularLaTabla() {
        when(operacionService.obtenerPorNumero("OP-2026-000001")).thenReturn(PagoServiceImplTest.operacion(EstadoCartera.VENCIDA));
        when(operacionService.obtener(1)).thenReturn(PagoServiceImplTest.operacion(EstadoCartera.VENCIDA));
        when(operacionService.listarCuotasVencidas(1, FECHA)).thenReturn(List.of(new CuotaOperacion(1, 1, 1, LocalDate.of(2026, 11, 30),
                new BigDecimal("775.41"), new BigDecimal("130.03"), new BigDecimal("6.00"), BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO,
                BigDecimal.ZERO, BigDecimal.ZERO, EstadoCuota.PENDIENTE, null, null)));
        abonoService.registrar("OP-2026-000001", peticion("2000.00"), "1799999901");
        verify(pagoService).aplicarPago(new PagoRecibido(UUID.fromString("aaaaaaaa-0000-0000-0000-000000000001"), 1,
                new BigDecimal("2000.00"), OrigenPago.ABONO_MANUAL, FECHA, "1799999901"));
        verify(operacionService, never()).recalcularPorAbono(any(), any(), any(), any(), any());
    }

    private PeticionRegistrarAbono peticion(String monto) {
        return new PeticionRegistrarAbono(UUID.fromString("aaaaaaaa-0000-0000-0000-000000000001"), new BigDecimal(monto),
                ModalidadAbono.DISMINUIR_CUOTA);
    }
}
