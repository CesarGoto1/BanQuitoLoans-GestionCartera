package com.grupob.banquito.gestioncartera.operacion.internal;

import static org.assertj.core.api.Assertions.assertThat;

import com.grupob.banquito.gestioncartera.operacion.ModalidadAbono;
import com.grupob.banquito.gestioncartera.operacion.SistemaAmortizacion;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

class CalculadoraAmortizacionTest {

    private static final BigDecimal MONTO = new BigDecimal("10000.00");
    private static final BigDecimal TEA = new BigDecimal("0.1677");
    private static final BigDecimal SEGURO = new BigDecimal("6.00");
    private static final LocalDate DESEMBOLSO = LocalDate.of(2026, 10, 31);

    private final CalculadoraAmortizacion calculadora = new CalculadoraAmortizacion();

    @Test
    void derivaTasaNominalYMensualDesdeLaTea() {
        assertThat(calculadora.expresarPorcentaje(calculadora.calcularTasaNominal(TEA))).isEqualByComparingTo("15.6042");
        assertThat(calculadora.expresarPorcentaje(calculadora.calcularTasaMensual(TEA))).isEqualByComparingTo("1.3003");
    }

    @Test
    void reproduceLaTablaFrancesaDelEjemploAlCentavo() {
        List<CuotaCalculada> tabla = generar(SistemaAmortizacion.FRANCES);
        String[][] esperado = {
                {"2026-11-30", "775.41", "130.03", "911.44", "9224.59"},
                {"2026-12-31", "785.49", "119.95", "911.44", "8439.10"},
                {"2027-01-31", "795.70", "109.74", "911.44", "7643.40"},
                {"2027-02-28", "806.05", "99.39", "911.44", "6837.35"},
                {"2027-03-31", "816.53", "88.91", "911.44", "6020.82"},
                {"2027-04-30", "827.15", "78.29", "911.44", "5193.67"},
                {"2027-05-31", "837.90", "67.54", "911.44", "4355.77"},
                {"2027-06-30", "848.80", "56.64", "911.44", "3506.97"},
                {"2027-07-31", "859.84", "45.60", "911.44", "2647.13"},
                {"2027-08-31", "871.02", "34.42", "911.44", "1776.11"},
                {"2027-09-30", "882.34", "23.10", "911.44", "893.77"},
                {"2027-10-31", "893.77", "11.62", "911.39", "0.00"}};
        assertThat(tabla).hasSize(12);
        for (int indice = 0; indice < esperado.length; indice++) {
            CuotaCalculada cuota = tabla.get(indice);
            assertThat(cuota.fechaVencimiento()).isEqualTo(LocalDate.parse(esperado[indice][0]));
            assertThat(cuota.capital()).isEqualByComparingTo(esperado[indice][1]);
            assertThat(cuota.interes()).isEqualByComparingTo(esperado[indice][2]);
            assertThat(cuota.valorCuota()).isEqualByComparingTo(esperado[indice][3]);
            assertThat(cuota.saldoPosterior()).isEqualByComparingTo(esperado[indice][4]);
        }
        assertThat(sumarIntereses(tabla)).isEqualByComparingTo("865.23");
    }

    @Test
    void reproduceLaTablaAlemanaDelEjemploAlCentavo() {
        List<CuotaCalculada> tabla = generar(SistemaAmortizacion.ALEMAN);
        assertThat(tabla.get(0).valorCuota()).isEqualByComparingTo("969.36");
        assertThat(tabla.get(0).interes()).isEqualByComparingTo("130.03");
        assertThat(tabla.get(1).valorCuota()).isEqualByComparingTo("958.53");
        assertThat(tabla.get(2).valorCuota()).isEqualByComparingTo("947.69");
        assertThat(tabla.get(11).capital()).isEqualByComparingTo("833.37");
        assertThat(tabla.get(11).valorCuota()).isEqualByComparingTo("850.21");
        assertThat(sumarIntereses(tabla)).isEqualByComparingTo("845.23");
    }

    @Test
    void abonoQueDisminuyeLaCuotaMantieneElPlazo() {
        List<CuotaCalculada> tabla = recalcular(ModalidadAbono.DISMINUIR_CUOTA);
        assertThat(tabla).hasSize(11);
        assertThat(tabla.get(0).interes()).isEqualByComparingTo("50.52");
        assertThat(tabla.get(0).valorCuota()).isEqualByComparingTo("716.73");
        assertThat(tabla.get(10).valorCuota()).isEqualByComparingTo("716.74");
        assertThat(sumarIntereses(tabla).add(new BigDecimal("130.03")).add(new BigDecimal("59.98"))).isEqualByComparingTo("723.48");
    }

    @Test
    void abonoQueDisminuyeElPlazoMantieneLaCuota() {
        List<CuotaCalculada> tabla = recalcular(ModalidadAbono.DISMINUIR_PLAZO);
        assertThat(tabla).hasSize(9);
        assertThat(tabla.get(0).valorCuota()).isEqualByComparingTo("911.44");
        CuotaCalculada ultima = tabla.getLast();
        assertThat(ultima.numeroCuota()).isEqualTo(10);
        assertThat(ultima.fechaVencimiento()).isEqualTo(LocalDate.of(2027, 8, 31));
        assertThat(ultima.valorCuota()).isEqualByComparingTo("459.31");
        assertThat(sumarIntereses(tabla).add(new BigDecimal("130.03")).add(new BigDecimal("59.98"))).isEqualByComparingTo("602.27");
    }

    @Test
    void calculaElInteresDevengadoDelAbonoPorDias() {
        BigDecimal interes = calculadora.calcularInteresDias(new BigDecimal("9224.59"), new BigDecimal("15.6042"), BigDecimal.valueOf(360),
                calculadora.contarDias(LocalDate.of(2026, 11, 30), LocalDate.of(2026, 12, 15)));
        assertThat(interes).isEqualByComparingTo("59.98");
    }

    private List<CuotaCalculada> generar(SistemaAmortizacion sistema) {
        return calculadora.generarTabla(MONTO, 12, sistema, calculadora.calcularTasaMensual(TEA), SEGURO, DESEMBOLSO);
    }

    private List<CuotaCalculada> recalcular(ModalidadAbono modalidad) {
        List<CuotaCalculada> original = generar(SistemaAmortizacion.FRANCES);
        List<CuotaVigente> vigentes = original.subList(1, 12).stream()
                .map(cuota -> new CuotaVigente(cuota.numeroCuota(), cuota.fechaVencimiento(), cuota.capital(), cuota.interes()))
                .toList();
        return calculadora.recalcularTabla(new BigDecimal("7284.57"), vigentes, new BigDecimal("50.52"), SistemaAmortizacion.FRANCES,
                modalidad, calculadora.calcularTasaMensual(TEA), SEGURO);
    }

    private BigDecimal sumarIntereses(List<CuotaCalculada> tabla) {
        return tabla.stream().map(CuotaCalculada::interes).reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
