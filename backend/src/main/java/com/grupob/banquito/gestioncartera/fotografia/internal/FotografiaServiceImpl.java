package com.grupob.banquito.gestioncartera.fotografia.internal;

import com.grupob.banquito.gestioncartera.devengo.DevengoService;
import com.grupob.banquito.gestioncartera.devengo.InteresAcumulado;
import com.grupob.banquito.gestioncartera.fotografia.ClasificacionFotografia;
import com.grupob.banquito.gestioncartera.fotografia.FotografiaDia;
import com.grupob.banquito.gestioncartera.fotografia.FotografiaService;
import com.grupob.banquito.gestioncartera.fotografia.OperacionFotografiada;
import com.grupob.banquito.gestioncartera.fotografia.ResultadoRegistroFotografia;
import com.grupob.banquito.gestioncartera.operacion.DatosOperacion;
import com.grupob.banquito.gestioncartera.operacion.MoraPendiente;
import com.grupob.banquito.gestioncartera.operacion.OperacionService;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FotografiaServiceImpl implements FotografiaService {

    private final FotografiaCarteraRepository fotografiaCarteraRepository;
    private final OperacionService operacionService;
    private final DevengoService devengoService;

    public FotografiaServiceImpl(FotografiaCarteraRepository fotografiaCarteraRepository, OperacionService operacionService,
            DevengoService devengoService) {
        this.fotografiaCarteraRepository = fotografiaCarteraRepository;
        this.operacionService = operacionService;
        this.devengoService = devengoService;
    }

    @Override
    @Transactional
    public ResultadoRegistroFotografia registrar(LocalDate fechaCorte, List<ClasificacionFotografia> clasificaciones, String usuario) {
        long existentes = fotografiaCarteraRepository.countByFechaCorte(fechaCorte);
        if (existentes > 0) {
            return new ResultadoRegistroFotografia(fechaCorte, (int) existentes, true);
        }
        Map<Integer, ClasificacionFotografia> porOperacion = clasificaciones.stream()
                .collect(Collectors.toMap(ClasificacionFotografia::idOperacion, Function.identity(), (primera, segunda) -> primera));
        Map<Integer, BigDecimal> intereses = devengoService.listarInteresAcumulado(fechaCorte).stream()
                .collect(Collectors.toMap(InteresAcumulado::idOperacion, InteresAcumulado::interes));
        Map<Integer, BigDecimal> moras = operacionService.listarMoraPendiente().stream()
                .collect(Collectors.toMap(MoraPendiente::idOperacion, MoraPendiente::mora));
        OffsetDateTime ahora = OffsetDateTime.now();
        List<FotografiaCartera> fotografias = new ArrayList<>();
        for (DatosOperacion operacion : operacionService.listarVigentes()) {
            ClasificacionFotografia clasificacion = porOperacion.get(operacion.idOperacion());
            if (clasificacion == null || clasificacion.codigoTramo() == null || clasificacion.codigoTramo().isBlank()) {
                throw new IllegalArgumentException("Falta el tramo de la operación " + operacion.numeroOperacion()
                        + " para la fotografía del " + fechaCorte + ".");
            }
            fotografias.add(nueva(fechaCorte, operacion, clasificacion, intereses.getOrDefault(operacion.idOperacion(), BigDecimal.ZERO),
                    moras.getOrDefault(operacion.idOperacion(), BigDecimal.ZERO), usuario, ahora));
        }
        fotografiaCarteraRepository.saveAll(fotografias);
        return new ResultadoRegistroFotografia(fechaCorte, fotografias.size(), false);
    }

    @Override
    @Transactional(readOnly = true)
    public FotografiaDia consultar(LocalDate fechaCorte) {
        List<OperacionFotografiada> operaciones = fotografiaCarteraRepository.findByFechaCorteOrderByIdOperacion(fechaCorte).stream()
                .map(this::convertir)
                .toList();
        return new FotografiaDia(fechaCorte, !operaciones.isEmpty(), operaciones);
    }

    private FotografiaCartera nueva(LocalDate fechaCorte, DatosOperacion operacion, ClasificacionFotografia clasificacion,
            BigDecimal interes, BigDecimal mora, String usuario, OffsetDateTime ahora) {
        FotografiaCartera fotografia = new FotografiaCartera();
        fotografia.setFechaCorte(fechaCorte);
        fotografia.setIdOperacion(operacion.idOperacion());
        fotografia.setNumeroOperacion(operacion.numeroOperacion());
        fotografia.setIdCliente(operacion.idCliente());
        fotografia.setEstadoCartera(operacion.estadoCartera());
        fotografia.setCodigoTramo(clasificacion.codigoTramo());
        fotografia.setDiasMora(operacion.diasMora());
        fotografia.setSaldoCapital(operacion.saldoCapital());
        fotografia.setValorProvision(dosDecimales(clasificacion.valorProvision()));
        fotografia.setInteresDevengadoAcumulado(interes.setScale(4, RoundingMode.HALF_UP));
        fotografia.setMoraAcumulada(mora.setScale(4, RoundingMode.HALF_UP));
        fotografia.setMontoOriginal(operacion.montoAprobado());
        fotografia.setPlazoMeses(operacion.plazoMeses());
        fotografia.setSistemaAmortizacion(operacion.sistemaAmortizacion());
        fotografia.setUsuarioCreacion(usuario);
        fotografia.setFechaCreacion(ahora);
        return fotografia;
    }

    private OperacionFotografiada convertir(FotografiaCartera fotografia) {
        return new OperacionFotografiada(fotografia.getIdOperacion(), fotografia.getNumeroOperacion(), fotografia.getIdCliente(),
                fotografia.getCodigoTramo(), fotografia.getEstadoCartera(), fotografia.getDiasMora(), fotografia.getSaldoCapital(),
                fotografia.getValorProvision(), fotografia.getInteresDevengadoAcumulado(), fotografia.getMoraAcumulada(),
                fotografia.getMontoOriginal(), fotografia.getPlazoMeses(), fotografia.getSistemaAmortizacion());
    }

    private BigDecimal dosDecimales(BigDecimal valor) {
        return (valor == null ? BigDecimal.ZERO : valor).setScale(2, RoundingMode.HALF_UP);
    }
}
