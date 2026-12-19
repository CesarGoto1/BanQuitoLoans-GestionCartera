package com.grupob.banquito.gestioncartera.parametro.internal;

import com.grupob.banquito.gestioncartera.parametro.CodigoParametro;
import com.grupob.banquito.gestioncartera.parametro.ParametroNoDisponibleException;
import com.grupob.banquito.gestioncartera.parametro.ParametroService;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;

@Service
@ConditionalOnProperty(name = "gestioncartera.integracion.parametrizacion", havingValue = "simulada")
public class ParametrizacionSimuladaGrpcClient implements ParametroService {

    private final Environment entorno;

    public ParametrizacionSimuladaGrpcClient(Environment entorno) {
        this.entorno = entorno;
    }

    @Override
    public BigDecimal obtenerValor(CodigoParametro codigoParametro, LocalDate fecha) {
        String valor = entorno.getProperty("gestioncartera.simulacion.parametros[" + codigoParametro.getCodigo() + "]");
        if (valor == null) {
            throw new ParametroNoDisponibleException("El parámetro " + codigoParametro.getCodigo() + " no está configurado.");
        }
        return new BigDecimal(valor);
    }
}
