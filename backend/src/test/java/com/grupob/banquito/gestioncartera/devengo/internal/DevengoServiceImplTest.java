package com.grupob.banquito.gestioncartera.devengo.internal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.grupob.banquito.gestioncartera.devengo.ResultadoDevengo;
import com.grupob.banquito.gestioncartera.operacion.CuotaQueVence;
import com.grupob.banquito.gestioncartera.operacion.DatosOperacion;
import com.grupob.banquito.gestioncartera.operacion.EstadoCartera;
import com.grupob.banquito.gestioncartera.operacion.OperacionService;
import com.grupob.banquito.gestioncartera.operacion.SistemaAmortizacion;
import com.grupob.banquito.gestioncartera.parametro.CodigoParametro;
import com.grupob.banquito.gestioncartera.parametro.ParametroService;
import jakarta.persistence.EntityManager;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class DevengoServiceImplTest {

    private static final LocalDate FECHA = LocalDate.of(2026, 11, 30);

    private final OperacionService operacionService = mock(OperacionService.class);
    private final DevengoDiarioRepository devengoRepository = mock(DevengoDiarioRepository.class);
    private final AjusteDevengoRepository ajusteRepository = mock(AjusteDevengoRepository.class);
    private final ParametroService parametroService = mock(ParametroService.class);
    private final DevengoServiceImpl devengoService = new DevengoServiceImpl(operacionService, devengoRepository, ajusteRepository,
            parametroService, mock(EntityManager.class));

    @BeforeEach
    void preparar() {
        when(parametroService.obtenerValor(CodigoParametro.BASE_DIAS, FECHA)).thenReturn(BigDecimal.valueOf(360));
        when(devengoRepository.save(any())).thenAnswer(invocacion -> invocacion.getArgument(0));
    }

    @Test
    void devengaInteresDiarioSobreElSaldoConBase360() {
        when(operacionService.listarQueDevengan(FECHA)).thenReturn(List.of(operacion(EstadoCartera.POR_VENCER)));
        when(operacionService.listarCuotasQueVencen(FECHA)).thenReturn(List.of());
        ResultadoDevengo resultado = devengoService.ejecutar(FECHA, "sistema");
        assertThat(resultado.operacionesProcesadas()).isEqualTo(1);
        assertThat(resultado.interesReconocido()).isEqualByComparingTo("4.3345");
    }

    @Test
    void operacionEnLitigioDevengaEnCuentasDeOrden() {
        when(operacionService.listarQueDevengan(FECHA)).thenReturn(List.of(operacion(EstadoCartera.EN_LITIGIO)));
        when(operacionService.listarCuotasQueVencen(FECHA)).thenReturn(List.of());
        ResultadoDevengo resultado = devengoService.ejecutar(FECHA, "sistema");
        assertThat(resultado.interesReconocido()).isEqualByComparingTo("0");
        assertThat(resultado.interesCuentasOrden()).isEqualByComparingTo("4.3345");
    }

    @Test
    void alVencerLaCuotaRegistraElAjusteContraElInteresDeLaTabla() {
        when(operacionService.listarQueDevengan(FECHA)).thenReturn(List.of());
        when(operacionService.listarCuotasQueVencen(FECHA)).thenReturn(List.of(new CuotaQueVence(1, 10, new BigDecimal("130.03"),
                LocalDate.of(2026, 10, 31), FECHA)));
        when(devengoRepository.sumarInteresDelPeriodo(1, LocalDate.of(2026, 10, 31), FECHA)).thenReturn(new BigDecimal("130.0350"));
        assertThat(devengoService.ejecutar(FECHA, "sistema").ajustesDevengo()).isEqualByComparingTo("-0.0050");
    }

    private DatosOperacion operacion(EstadoCartera estado) {
        return new DatosOperacion(1, "OP-2026-000001", 1, 1, "1721001400", "2200000001", new BigDecimal("10000.00"), 12,
                SistemaAmortizacion.FRANCES, new BigDecimal("0.1677"), new BigDecimal("15.6042"), new BigDecimal("1.3003"),
                new BigDecimal("6.00"), new BigDecimal("50.00"), new BigDecimal("9950.00"), new BigDecimal("10000.00"), 0, estado,
                LocalDate.of(2026, 10, 31), null, null);
    }
}
