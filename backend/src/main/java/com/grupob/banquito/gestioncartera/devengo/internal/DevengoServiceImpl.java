package com.grupob.banquito.gestioncartera.devengo.internal;

import com.grupob.banquito.gestioncartera.devengo.DevengoService;
import com.grupob.banquito.gestioncartera.devengo.InteresAcumulado;
import com.grupob.banquito.gestioncartera.devengo.ResultadoDevengo;
import com.grupob.banquito.gestioncartera.operacion.CuotaQueVence;
import com.grupob.banquito.gestioncartera.operacion.DatosOperacion;
import com.grupob.banquito.gestioncartera.operacion.EstadoCartera;
import com.grupob.banquito.gestioncartera.operacion.OperacionService;
import com.grupob.banquito.gestioncartera.parametro.CodigoParametro;
import com.grupob.banquito.gestioncartera.parametro.ParametroService;
import jakarta.persistence.EntityManager;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DevengoServiceImpl implements DevengoService {

    private static final BigDecimal CIEN = BigDecimal.valueOf(100);

    private final OperacionService operacionService;
    private final DevengoDiarioRepository devengoDiarioRepository;
    private final AjusteDevengoRepository ajusteDevengoRepository;
    private final ParametroService parametroService;
    private final EntityManager entityManager;

    public DevengoServiceImpl(OperacionService operacionService, DevengoDiarioRepository devengoDiarioRepository,
            AjusteDevengoRepository ajusteDevengoRepository, ParametroService parametroService,
            EntityManager entityManager) {
        this.operacionService = operacionService;
        this.devengoDiarioRepository = devengoDiarioRepository;
        this.ajusteDevengoRepository = ajusteDevengoRepository;
        this.parametroService = parametroService;
        this.entityManager = entityManager;
    }

    @Override
    @Transactional(readOnly = true)
    public List<InteresAcumulado> listarInteresAcumulado(LocalDate fecha) {
        return devengoDiarioRepository.listarInteresAcumulado(fecha);
    }

    @Override
    @Transactional
    public ResultadoDevengo ejecutar(LocalDate fecha, String usuario) {
        BigDecimal baseDias = parametroService.obtenerValor(CodigoParametro.BASE_DIAS, fecha);
        OffsetDateTime ahora = OffsetDateTime.now();
        BigDecimal reconocido = BigDecimal.ZERO;
        BigDecimal cuentasOrden = BigDecimal.ZERO;
        int procesadas = 0;
        List<DatosOperacion> operaciones = operacionService.listarQueDevengan(fecha);
        Set<Integer> devengadas = devengoDiarioRepository.listarOperacionesDevengadas(fecha);
        entityManager.clear();
        List<DevengoDiario> nuevos = new ArrayList<>();
        for (DatosOperacion operacion : operaciones) {
            if (devengadas.contains(operacion.idOperacion())) {
                continue;
            }
            BigDecimal interes = operacion.saldoCapital().multiply(operacion.tasaNominal())
                    .divide(CIEN.multiply(baseDias), 4, RoundingMode.HALF_UP);
            boolean enResultados = operacion.estadoCartera() != EstadoCartera.EN_LITIGIO;
            DevengoDiario devengo = new DevengoDiario();
            devengo.setIdOperacion(operacion.idOperacion());
            devengo.setFechaDevengo(fecha);
            devengo.setSaldoBase(operacion.saldoCapital());
            devengo.setTasaNominal(operacion.tasaNominal());
            devengo.setBaseDias(baseDias.intValue());
            devengo.setInteresDevengado(interes);
            devengo.setReconocidoEnResultados(enResultados);
            devengo.setUsuarioCreacion(usuario);
            devengo.setFechaCreacion(ahora);
            nuevos.add(devengo);
            procesadas++;
            if (enResultados) {
                reconocido = reconocido.add(interes);
            } else {
                cuentasOrden = cuentasOrden.add(interes);
            }
        }
        devengoDiarioRepository.saveAll(nuevos);
        entityManager.flush();
        entityManager.clear();
        BigDecimal ajustes = BigDecimal.ZERO;
        for (CuotaQueVence cuota : operacionService.listarCuotasQueVencen(fecha)) {
            if (ajusteDevengoRepository.existsByIdCuota(cuota.idCuota())) {
                continue;
            }
            BigDecimal devengado = devengoDiarioRepository.sumarInteresDelPeriodo(cuota.idOperacion(), cuota.inicioPeriodo(), fecha)
                    .setScale(4, RoundingMode.HALF_UP);
            BigDecimal ajuste = cuota.valorInteres().subtract(devengado);
            AjusteDevengo registro = new AjusteDevengo();
            registro.setIdCuota(cuota.idCuota());
            registro.setFechaNegocio(fecha);
            registro.setInteresDevengado(devengado);
            registro.setInteresCuota(cuota.valorInteres());
            registro.setAjuste(ajuste);
            registro.setUsuarioCreacion(usuario);
            registro.setFechaCreacion(ahora);
            ajusteDevengoRepository.save(registro);
            ajustes = ajustes.add(ajuste);
        }
        return new ResultadoDevengo(fecha, procesadas, reconocido, cuentasOrden, ajustes);
    }
}
