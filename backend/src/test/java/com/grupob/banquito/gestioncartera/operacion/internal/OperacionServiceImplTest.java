package com.grupob.banquito.gestioncartera.operacion.internal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.grupob.banquito.gestioncartera.contabilidad.RegistroContableService;
import com.grupob.banquito.gestioncartera.operacion.DatosOperacion;
import com.grupob.banquito.gestioncartera.operacion.EstadoCartera;
import com.grupob.banquito.gestioncartera.operacion.MoraCliente;
import com.grupob.banquito.gestioncartera.operacion.MoraCuota;
import com.grupob.banquito.gestioncartera.parametro.ParametroService;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class OperacionServiceImplTest {

    private static final String CEDULA = "1700000001";

    private static final LocalDate FECHA = LocalDate.of(2026, 12, 9);

    private final OperacionRepository operacionRepository = mock(OperacionRepository.class);
    private final CuotaRepository cuotaRepository = mock(CuotaRepository.class);
    private final CambioEstadoOperacionRepository cambioEstadoOperacionRepository = mock(CambioEstadoOperacionRepository.class);
    private final OperacionServiceImpl operacionService = new OperacionServiceImpl(operacionRepository,
            cuotaRepository, cambioEstadoOperacionRepository, mock(CalculadoraAmortizacion.class),
            mock(ParametroService.class), mock(RegistroAutorizacion.class), mock(RegistroContableService.class));

    @Test
    void clienteConOperacionEnMoraTieneMora() {
        when(operacionRepository.obtenerDiasMoraMaximo(CEDULA)).thenReturn(Optional.of(45));
        MoraCliente mora = operacionService.consultarMoraCliente(CEDULA);
        assertThat(mora.tieneMora()).isTrue();
        assertThat(mora.diasMoraMaximo()).isEqualTo(45);
    }

    @Test
    void clienteSinOperacionesEnMoraNoTieneMora() {
        when(operacionRepository.obtenerDiasMoraMaximo(CEDULA)).thenReturn(Optional.empty());
        MoraCliente mora = operacionService.consultarMoraCliente(CEDULA);
        assertThat(mora.tieneMora()).isFalse();
        assertThat(mora.diasMoraMaximo()).isZero();
    }

    @Test
    void cedulaVaciaNoSePuedeConsultar() {
        assertThatThrownBy(() -> operacionService.consultarMoraCliente(" "))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void registraLaMoraDelDiaYPasaLaOperacionAVencida() {
        Operacion operacion = operacion(EstadoCartera.POR_VENCER, null);
        when(operacionRepository.findById(7)).thenReturn(Optional.of(operacion));
        when(cuotaRepository.findByOperacionIdOperacionOrderByNumeroCuota(7)).thenReturn(List.of(cuota(operacion)));

        DatosOperacion resultado = operacionService.registrarMora(7, 9, List.of(new MoraCuota(1, new BigDecimal("3.33"))), FECHA, "sistema");

        assertThat(resultado.diasMora()).isEqualTo(9);
        assertThat(resultado.estadoCartera()).isEqualTo(EstadoCartera.VENCIDA);
        assertThat(operacion.getFechaUltimaMora()).isEqualTo(FECHA);
        verify(cambioEstadoOperacionRepository).save(any());
    }

    @Test
    void noVuelveAAcumularLaMoraDeUnDiaYaRegistrado() {
        Operacion operacion = operacion(EstadoCartera.VENCIDA, FECHA);
        operacion.setDiasMora(9);
        when(operacionRepository.findById(7)).thenReturn(Optional.of(operacion));

        DatosOperacion resultado = operacionService.registrarMora(7, 9, List.of(new MoraCuota(1, new BigDecimal("3.70"))), FECHA, "sistema");

        assertThat(resultado.diasMora()).isEqualTo(9);
        verify(cuotaRepository, never()).findByOperacionIdOperacionOrderByNumeroCuota(7);
    }

    @Test
    void guardaElCapitalPendienteAlCastigar() {
        Operacion operacion = operacion(EstadoCartera.EN_LITIGIO, FECHA);
        operacion.setSaldoCapital(new BigDecimal("1250.40"));
        when(operacionRepository.findById(7)).thenReturn(Optional.of(operacion));

        operacionService.cambiarEstado(7, EstadoCartera.CASTIGADA, "CASTIGO", FECHA, "sistema");
        operacion.setSaldoCapital(new BigDecimal("900.00"));

        assertThat(operacion.getFechaCastigo()).isEqualTo(FECHA);
        assertThat(operacion.getMontoCastigado()).isEqualByComparingTo("1250.40");
    }

    private Operacion operacion(EstadoCartera estado, LocalDate fechaUltimaMora) {
        Operacion operacion = new Operacion();
        operacion.setIdOperacion(7);
        operacion.setEstadoCartera(estado);
        operacion.setDiasMora(0);
        operacion.setFechaUltimaMora(fechaUltimaMora);
        return operacion;
    }

    private Cuota cuota(Operacion operacion) {
        Cuota cuota = new Cuota();
        cuota.setOperacion(operacion);
        cuota.setNumeroCuota(1);
        cuota.setMoraAcumulada(new BigDecimal("2.96"));
        cuota.setMoraPagada(BigDecimal.ZERO);
        return cuota;
    }
}
