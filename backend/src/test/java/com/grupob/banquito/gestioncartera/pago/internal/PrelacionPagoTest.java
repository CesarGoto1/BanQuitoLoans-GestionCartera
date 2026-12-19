package com.grupob.banquito.gestioncartera.pago.internal;

import static org.assertj.core.api.Assertions.assertThat;

import com.grupob.banquito.gestioncartera.operacion.AplicacionCuota;
import com.grupob.banquito.gestioncartera.operacion.CuotaOperacion;
import com.grupob.banquito.gestioncartera.operacion.EstadoCuota;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

class PrelacionPagoTest {

    private static final LocalDate FECHA_PAGO = LocalDate.of(2026, 12, 10);

    private final PrelacionPago prelacionPago = new PrelacionPago();

    @Test
    void pagoCompletoCubreSeguroMoraInteresYCapitalEnEseOrden() {
        ResultadoPrelacion resultado = prelacionPago.aplicar(cuotas(), new BigDecimal("914.77"), FECHA_PAGO);
        AplicacionCuota primera = resultado.aplicaciones().getFirst();
        assertThat(resultado.aplicaciones()).hasSize(1);
        assertThat(primera.seguro()).isEqualByComparingTo("6.00");
        assertThat(primera.mora()).isEqualByComparingTo("3.33");
        assertThat(primera.interes()).isEqualByComparingTo("130.03");
        assertThat(primera.capital()).isEqualByComparingTo("775.41");
        assertThat(resultado.excedente()).isEqualByComparingTo("0");
    }

    @Test
    void pagoParcialDejaCapitalPendienteEnLaCuotaVencida() {
        ResultadoPrelacion resultado = prelacionPago.aplicar(cuotas(), new BigDecimal("500.00"), FECHA_PAGO);
        AplicacionCuota primera = resultado.aplicaciones().getFirst();
        assertThat(primera.capital()).isEqualByComparingTo("360.64");
        assertThat(new BigDecimal("775.41").subtract(primera.capital())).isEqualByComparingTo("414.77");
    }

    @Test
    void excedenteSeAplicaALaCuotaEnCursoYLuegoComoAnticipado() {
        ResultadoPrelacion resultado = prelacionPago.aplicar(cuotas(), new BigDecimal("2000.00"), FECHA_PAGO);
        assertThat(resultado.aplicaciones()).hasSize(3);
        assertThat(resultado.aplicaciones().get(1).anticipada()).isFalse();
        assertThat(resultado.aplicaciones().get(2).anticipada()).isTrue();
    }

    @Test
    void sobrepagoQuedaComoExcedenteParaDevolver() {
        ResultadoPrelacion resultado = prelacionPago.aplicar(cuotas(), new BigDecimal("5000.00"), FECHA_PAGO);
        BigDecimal aplicado = resultado.aplicaciones().stream().map(AplicacionCuota::total).reduce(BigDecimal.ZERO, BigDecimal::add);
        assertThat(aplicado).isEqualByComparingTo("2737.65");
        assertThat(resultado.excedente()).isEqualByComparingTo("2262.35");
    }

    private List<CuotaOperacion> cuotas() {
        return List.of(
                cuota(1, 1, "2026-11-30", "775.41", "130.03", "3.33"),
                cuota(2, 2, "2026-12-31", "785.49", "119.95", "0"),
                cuota(3, 3, "2027-01-31", "795.70", "109.74", "0"));
    }

    private CuotaOperacion cuota(int idCuota, int numero, String vencimiento, String capital, String interes, String mora) {
        return new CuotaOperacion(idCuota, 1, numero, LocalDate.parse(vencimiento), new BigDecimal(capital), new BigDecimal(interes),
                new BigDecimal("6.00"), new BigDecimal(mora), BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO,
                EstadoCuota.PENDIENTE, null, null);
    }
}
