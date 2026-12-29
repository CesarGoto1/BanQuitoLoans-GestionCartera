package com.grupob.banquito.gestioncartera.fotografia.internal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.grupob.banquito.gestioncartera.devengo.DevengoService;
import com.grupob.banquito.gestioncartera.devengo.InteresAcumulado;
import com.grupob.banquito.gestioncartera.fotografia.ClasificacionFotografia;
import com.grupob.banquito.gestioncartera.fotografia.FotografiaDia;
import com.grupob.banquito.gestioncartera.fotografia.ResultadoRegistroFotografia;
import com.grupob.banquito.gestioncartera.operacion.DatosOperacion;
import com.grupob.banquito.gestioncartera.operacion.EstadoCartera;
import com.grupob.banquito.gestioncartera.operacion.MoraPendiente;
import com.grupob.banquito.gestioncartera.operacion.OperacionService;
import com.grupob.banquito.gestioncartera.operacion.SistemaAmortizacion;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

class FotografiaServiceImplTest {

    private static final LocalDate FECHA = LocalDate.of(2026, 11, 3);

    private final FotografiaCarteraRepository repositorio = mock(FotografiaCarteraRepository.class);
    private final OperacionService operacionService = mock(OperacionService.class);
    private final DevengoService devengoService = mock(DevengoService.class);
    private final FotografiaServiceImpl servicio = new FotografiaServiceImpl(repositorio, operacionService, devengoService);

    @Test
    @SuppressWarnings("unchecked")
    void guardaUnaFotografiaPorOperacionVigenteConTramoProvisionInteresYMora() {
        when(operacionService.listarVigentes()).thenReturn(List.of(operacion(2, EstadoCartera.VENCIDA, 3)));
        when(operacionService.listarMoraPendiente()).thenReturn(List.of(new MoraPendiente(2, new BigDecimal("1.02"))));
        when(devengoService.listarInteresAcumulado(FECHA)).thenReturn(List.of(new InteresAcumulado(2, new BigDecimal("12.5000"))));

        ResultadoRegistroFotografia resultado = servicio.registrar(FECHA,
                List.of(new ClasificacionFotografia(2, "MORA_1", new BigDecimal("496.80"))), "1799999901");

        ArgumentCaptor<List<FotografiaCartera>> guardadas = ArgumentCaptor.forClass(List.class);
        verify(repositorio).saveAll(guardadas.capture());
        FotografiaCartera fotografia = guardadas.getValue().getFirst();
        assertThat(resultado.operaciones()).isEqualTo(1);
        assertThat(resultado.repetida()).isFalse();
        assertThat(fotografia.getCodigoTramo()).isEqualTo("MORA_1");
        assertThat(fotografia.getEstadoCartera()).isEqualTo(EstadoCartera.VENCIDA);
        assertThat(fotografia.getDiasMora()).isEqualTo(3);
        assertThat(fotografia.getValorProvision()).isEqualByComparingTo("496.80");
        assertThat(fotografia.getInteresDevengadoAcumulado()).isEqualByComparingTo("12.5");
        assertThat(fotografia.getMoraAcumulada()).isEqualByComparingTo("1.02");
        assertThat(fotografia.getMontoOriginal()).isEqualByComparingTo("10000.00");
    }

    @Test
    void noModificaUnaFotografiaYaTomada() {
        when(repositorio.countByFechaCorte(FECHA)).thenReturn(4L);

        ResultadoRegistroFotografia resultado = servicio.registrar(FECHA, List.of(), "1799999901");

        assertThat(resultado.repetida()).isTrue();
        assertThat(resultado.operaciones()).isEqualTo(4);
        verify(repositorio, never()).saveAll(anyList());
    }

    @Test
    void rechazaUnaOperacionVigenteSinTramo() {
        when(operacionService.listarVigentes()).thenReturn(List.of(operacion(2, EstadoCartera.POR_VENCER, 0)));

        assertThatThrownBy(() -> servicio.registrar(FECHA, List.of(), "1799999901"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("OP-2026-000002");
    }

    @Test
    void unaFechaSinFotografiaNoEstaConfirmada() {
        FotografiaDia fotografia = servicio.consultar(FECHA);

        assertThat(fotografia.confirmada()).isFalse();
        assertThat(fotografia.operaciones()).isEmpty();
    }

    private DatosOperacion operacion(int id, EstadoCartera estado, int diasMora) {
        return new DatosOperacion(id, "OP-2026-00000" + id, id, 9, "1761001054", "2200000001", new BigDecimal("10000.00"), 12,
                SistemaAmortizacion.FRANCES, new BigDecimal("0.1677"), new BigDecimal("15.6042"), new BigDecimal("1.3003"),
                new BigDecimal("6.00"), new BigDecimal("50.00"), new BigDecimal("9950.00"), new BigDecimal("9936.03"), diasMora,
                estado, LocalDate.of(2026, 9, 30), null, null);
    }
}
