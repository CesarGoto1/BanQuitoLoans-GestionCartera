package com.grupob.banquito.gestioncartera.pago.internal;

import com.grupob.banquito.gestioncartera.operacion.AplicacionCuota;
import com.grupob.banquito.gestioncartera.operacion.CuotaOperacion;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class PrelacionPago {

    public ResultadoPrelacion aplicar(List<CuotaOperacion> cuotasPendientes, BigDecimal monto, LocalDate fecha) {
        List<AplicacionCuota> aplicaciones = new ArrayList<>();
        BigDecimal restante = monto;
        Integer numeroCuotaEnCurso = cuotasPendientes.stream()
                .filter(cuota -> !cuota.fechaVencimiento().isBefore(fecha))
                .map(CuotaOperacion::numeroCuota)
                .findFirst()
                .orElse(null);
        for (CuotaOperacion cuota : cuotasPendientes) {
            if (restante.signum() == 0) {
                break;
            }
            BigDecimal seguro = restante.min(cuota.seguroPendiente());
            restante = restante.subtract(seguro);
            BigDecimal mora = restante.min(cuota.moraPendiente());
            restante = restante.subtract(mora);
            BigDecimal interes = restante.min(cuota.interesPendiente());
            restante = restante.subtract(interes);
            BigDecimal capital = restante.min(cuota.capitalPendiente());
            restante = restante.subtract(capital);
            boolean anticipada = numeroCuotaEnCurso != null && cuota.numeroCuota() > numeroCuotaEnCurso;
            AplicacionCuota aplicacion = new AplicacionCuota(cuota.idCuota(), cuota.numeroCuota(), seguro, mora, interes, capital, anticipada);
            if (aplicacion.total().signum() > 0) {
                aplicaciones.add(aplicacion);
            }
        }
        return new ResultadoPrelacion(aplicaciones, restante);
    }
}
