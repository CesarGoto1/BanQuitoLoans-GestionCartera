package com.grupob.banquito.gestioncartera.operacion.internal;

import com.grupob.banquito.gestioncartera.operacion.ModalidadAbono;
import com.grupob.banquito.gestioncartera.operacion.SistemaAmortizacion;
import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class CalculadoraAmortizacion {

    private static final MathContext PRECISION = new MathContext(34);
    private static final BigDecimal DOCE = BigDecimal.valueOf(12);
    private static final BigDecimal CIEN = BigDecimal.valueOf(100);
    private static final int ITERACIONES_RAIZ = 60;

    public BigDecimal calcularTasaMensual(BigDecimal tea) {
        BigDecimal base = BigDecimal.ONE.add(tea);
        BigDecimal raiz = BigDecimal.ONE.add(tea.divide(DOCE, PRECISION));
        for (int iteracion = 0; iteracion < ITERACIONES_RAIZ; iteracion++) {
            BigDecimal potencia = raiz.pow(11, PRECISION);
            BigDecimal diferencia = potencia.multiply(raiz, PRECISION).subtract(base, PRECISION);
            raiz = raiz.subtract(diferencia.divide(DOCE.multiply(potencia, PRECISION), PRECISION), PRECISION);
        }
        return raiz.subtract(BigDecimal.ONE, PRECISION);
    }

    public BigDecimal calcularTasaNominal(BigDecimal tea) {
        return calcularTasaMensual(tea).multiply(DOCE, PRECISION);
    }

    public BigDecimal expresarPorcentaje(BigDecimal tasa) {
        return tasa.multiply(CIEN).setScale(4, RoundingMode.HALF_UP);
    }

    public BigDecimal calcularInteresDias(BigDecimal saldo, BigDecimal tasaNominalPorcentaje, BigDecimal baseDias, long dias) {
        return saldo.multiply(tasaNominalPorcentaje)
                .multiply(BigDecimal.valueOf(dias))
                .divide(CIEN.multiply(baseDias), 2, RoundingMode.HALF_UP);
    }

    public List<CuotaCalculada> generarTabla(BigDecimal monto, int plazoMeses, SistemaAmortizacion sistema,
            BigDecimal tasaMensual, BigDecimal seguro, LocalDate fechaDesembolso) {
        List<CuotaCalculada> tabla = new ArrayList<>();
        BigDecimal saldo = monto;
        BigDecimal cuotaFija = calcularCuotaFrancesa(monto, plazoMeses, tasaMensual);
        BigDecimal capitalFijo = redondear(monto.divide(BigDecimal.valueOf(plazoMeses), PRECISION));
        for (int numero = 1; numero <= plazoMeses; numero++) {
            BigDecimal interes = redondear(saldo.multiply(tasaMensual, PRECISION));
            BigDecimal capital = sistema == SistemaAmortizacion.FRANCES ? cuotaFija.subtract(interes) : capitalFijo;
            if (numero == plazoMeses || capital.compareTo(saldo) > 0) {
                capital = saldo;
            }
            saldo = saldo.subtract(capital);
            tabla.add(new CuotaCalculada(numero, fechaDesembolso.plusMonths(numero), capital, interes, seguro, saldo));
        }
        return tabla;
    }

    public List<CuotaCalculada> recalcularTabla(BigDecimal saldo, List<CuotaVigente> cuotasVigentes, BigDecimal interesPrimeraCuota,
            SistemaAmortizacion sistema, ModalidadAbono modalidad, BigDecimal tasaMensual, BigDecimal seguro) {
        int restantes = cuotasVigentes.size();
        CuotaVigente primera = cuotasVigentes.getFirst();
        BigDecimal valorFijo = calcularValorFijo(saldo, restantes, interesPrimeraCuota, sistema, modalidad, tasaMensual, primera);
        List<CuotaCalculada> tabla = new ArrayList<>();
        BigDecimal saldoPendiente = saldo;
        for (int posicion = 0; posicion < restantes && saldoPendiente.signum() > 0; posicion++) {
            CuotaVigente vigente = cuotasVigentes.get(posicion);
            BigDecimal interes = posicion == 0 ? interesPrimeraCuota : redondear(saldoPendiente.multiply(tasaMensual, PRECISION));
            BigDecimal capital = sistema == SistemaAmortizacion.FRANCES ? valorFijo.subtract(interes) : valorFijo;
            if (posicion == restantes - 1 || capital.compareTo(saldoPendiente) > 0) {
                capital = saldoPendiente;
            }
            saldoPendiente = saldoPendiente.subtract(capital);
            tabla.add(new CuotaCalculada(vigente.numeroCuota(), vigente.fechaVencimiento(), capital, interes, seguro, saldoPendiente));
        }
        return tabla;
    }

    public long contarDias(LocalDate desde, LocalDate hasta) {
        return ChronoUnit.DAYS.between(desde, hasta);
    }

    private BigDecimal calcularValorFijo(BigDecimal saldo, int restantes, BigDecimal interesPrimeraCuota, SistemaAmortizacion sistema,
            ModalidadAbono modalidad, BigDecimal tasaMensual, CuotaVigente primera) {
        if (modalidad == ModalidadAbono.DISMINUIR_PLAZO) {
            return sistema == SistemaAmortizacion.FRANCES ? primera.capital().add(primera.interes()) : primera.capital();
        }
        if (sistema == SistemaAmortizacion.ALEMAN) {
            return redondear(saldo.divide(BigDecimal.valueOf(restantes), PRECISION));
        }
        if (restantes == 1) {
            return saldo.add(interesPrimeraCuota);
        }
        BigDecimal factor = calcularFactorAnualidad(restantes - 1, tasaMensual);
        return redondear(saldo.add(interesPrimeraCuota).multiply(factor, PRECISION).divide(BigDecimal.ONE.add(factor), PRECISION));
    }

    private BigDecimal calcularCuotaFrancesa(BigDecimal monto, int plazoMeses, BigDecimal tasaMensual) {
        return redondear(monto.multiply(calcularFactorAnualidad(plazoMeses, tasaMensual), PRECISION));
    }

    private BigDecimal calcularFactorAnualidad(int periodos, BigDecimal tasaMensual) {
        if (tasaMensual.signum() == 0) {
            return BigDecimal.ONE.divide(BigDecimal.valueOf(periodos), PRECISION);
        }
        BigDecimal descuento = BigDecimal.ONE.divide(BigDecimal.ONE.add(tasaMensual).pow(periodos, PRECISION), PRECISION);
        return tasaMensual.divide(BigDecimal.ONE.subtract(descuento), PRECISION);
    }

    private BigDecimal redondear(BigDecimal valor) {
        return valor.setScale(2, RoundingMode.HALF_UP);
    }
}
