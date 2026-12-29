package com.grupob.banquito.gestioncartera.pago.internal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.grupob.banquito.gestioncartera.contabilidad.PagoContable;
import com.grupob.banquito.gestioncartera.contabilidad.RegistroContableService;
import com.grupob.banquito.gestioncartera.operacion.DatosOperacion;
import com.grupob.banquito.gestioncartera.operacion.EstadoCartera;
import com.grupob.banquito.gestioncartera.operacion.OperacionService;
import com.grupob.banquito.gestioncartera.operacion.SistemaAmortizacion;
import com.grupob.banquito.gestioncartera.pago.OrigenPago;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

class RegistroPagoTest {

    private static final LocalDate FECHA = LocalDate.of(2026, 11, 30);

    private final PagoRepository pagoRepository = mock(PagoRepository.class);
    private final DetallePagoRepository detallePagoRepository = mock(DetallePagoRepository.class);
    private final RegistroContableService registroContable = mock(RegistroContableService.class);
    private final RegistroPago registroPago = new RegistroPago(pagoRepository, detallePagoRepository, mock(OperacionService.class),
            registroContable);

    @Test
    void registraElAsientoConLosRubrosAplicadosYElEstadoPrevioDeLaOperacion() {
        when(pagoRepository.save(any(Pago.class))).thenAnswer(invocacion -> invocacion.getArgument(0));
        UUID cobro = UUID.randomUUID();
        registroPago.guardar(operacion(EstadoCartera.VENCIDA), cobro, cobro.toString(), OrigenPago.DEBITO_AUTOMATICO,
                new BigDecimal("911.44"), BigDecimal.ZERO, FECHA, false,
                List.of(new MovimientoPago(1, new BigDecimal("6.00"), new BigDecimal("3.10"), new BigDecimal("130.00"),
                                new BigDecimal("700.00"), BigDecimal.ZERO),
                        new MovimientoPago(2, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO,
                                new BigDecimal("72.34"))),
                "sistema");
        ArgumentCaptor<PagoContable> asiento = ArgumentCaptor.forClass(PagoContable.class);
        verify(registroContable).registrarPago(asiento.capture());
        PagoContable pago = asiento.getValue();
        assertThat(pago.clavePago()).isEqualTo(cobro.toString());
        assertThat(pago.estadoCartera()).isEqualTo("VENCIDA");
        assertThat(pago.seguro()).isEqualByComparingTo("6.00");
        assertThat(pago.mora()).isEqualByComparingTo("3.10");
        assertThat(pago.interes()).isEqualByComparingTo("130.00");
        assertThat(pago.capital()).isEqualByComparingTo("772.34");
        assertThat(pago.seguro().add(pago.mora()).add(pago.interes()).add(pago.capital())).isEqualByComparingTo("911.44");
    }

    private DatosOperacion operacion(EstadoCartera estado) {
        return new DatosOperacion(1, "OP-2026-000001", 1, 1, "1721001400", "2200000001", new BigDecimal("10000.00"), 12,
                SistemaAmortizacion.FRANCES, new BigDecimal("0.1677"), new BigDecimal("15.6042"), new BigDecimal("1.3003"),
                new BigDecimal("6.00"), new BigDecimal("50.00"), new BigDecimal("9950.00"), new BigDecimal("10000.00"), 35,
                estado, FECHA.minusMonths(2), null, null);
    }
}
