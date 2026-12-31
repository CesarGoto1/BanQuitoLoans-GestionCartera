package com.grupob.banquito.gestioncartera.reporteburo.internal;

import com.grupob.banquito.gestioncartera.fotografia.FotografiaDia;
import com.grupob.banquito.gestioncartera.fotografia.FotografiaService;
import com.grupob.banquito.gestioncartera.fotografia.OperacionFotografiada;
import com.grupob.banquito.gestioncartera.operacion.EstadoCartera;
import com.grupob.banquito.gestioncartera.operacion.OperacionReporte;
import com.grupob.banquito.gestioncartera.operacion.OperacionService;
import com.grupob.banquito.gestioncartera.reporteburo.BuroNoDisponibleException;
import com.grupob.banquito.gestioncartera.reporteburo.EnvioReporte;
import com.grupob.banquito.gestioncartera.reporteburo.ReporteBuro;
import com.grupob.banquito.gestioncartera.reporteburo.ReporteBuro.ResumenReporte;
import com.grupob.banquito.gestioncartera.reporteburo.ReporteBuroService;
import com.grupob.banquito.gestioncartera.reporteburo.ReporteNoDisponibleException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class ReporteBuroServiceImpl implements ReporteBuroService {

    private static final DateTimeFormatter FORMATO_PERIODO = DateTimeFormatter.ofPattern("yyyyMM");
    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final String TIPO_IDENTIFICACION = "CEDULA";
    private static final String TIPO_CREDITO = "CONSUMO";

    private final FotografiaService fotografiaService;
    private final OperacionService operacionService;
    private final BuroRestClient buroRestClient;
    private final RegistroEnvioBuro registroEnvioBuro;
    private final String entidad;

    public ReporteBuroServiceImpl(FotografiaService fotografiaService, OperacionService operacionService,
            BuroRestClient buroRestClient, RegistroEnvioBuro registroEnvioBuro,
            @Value("${gestioncartera.buro.entidad}") String entidad) {
        this.fotografiaService = fotografiaService;
        this.operacionService = operacionService;
        this.buroRestClient = buroRestClient;
        this.registroEnvioBuro = registroEnvioBuro;
        this.entidad = entidad;
    }

    @Override
    public ReporteBuro generar(YearMonth periodo) {
        LocalDate fechaCorte = periodo.atEndOfMonth();
        FotografiaDia fotografia = fotografiaService.consultar(fechaCorte);
        if (!fotografia.confirmada()) {
            throw new ReporteNoDisponibleException("El reporte de este mes estará disponible después del cierre del "
                    + fechaCorte.format(FORMATO_FECHA) + ".");
        }
        List<Integer> ids = fotografia.operaciones().stream().map(OperacionFotografiada::idOperacion).toList();
        Map<Integer, OperacionReporte> operaciones = operacionService.listarParaReporte(ids).stream()
                .collect(Collectors.toMap(OperacionReporte::idOperacion, Function.identity()));
        List<Registro> registros = new ArrayList<>();
        fotografia.operaciones().forEach(foto -> registros.add(registroDeFotografia(foto, operaciones.get(foto.idOperacion()))));
        operacionService.listarCanceladas(periodo.atDay(1), fechaCorte).stream()
                .filter(operacion -> !operaciones.containsKey(operacion.idOperacion()))
                .forEach(operacion -> registros.add(new Registro(operacion, EstadoBuro.CANCELADA, BigDecimal.ZERO, 0,
                        BigDecimal.ZERO)));
        registros.sort(Comparator.comparing(registro -> registro.operacion().numeroOperacion()));
        String codigoPeriodo = periodo.format(FORMATO_PERIODO);
        return new ReporteBuro(codigoPeriodo, entidad, "BURO_" + codigoPeriodo + "_" + entidad + ".txt", fechaCorte,
                resumir(registros), registros.stream().map(this::linea).toList());
    }

    @Override
    public EnvioReporte enviar(YearMonth periodo, String usuario) {
        ReporteBuro reporte = generar(periodo);
        EnvioReporteBuro envio = new EnvioReporteBuro(reporte, usuario);
        try {
            envio.confirmar(buroRestClient.cargar(reporte.nombreArchivo(), reporte.contenido()), usuario);
        } catch (BuroNoDisponibleException excepcion) {
            envio.fallar(excepcion.getMessage());
        }
        return registroEnvioBuro.guardar(envio);
    }

    @Override
    public EnvioReporte actualizar(Integer idEnvio, String usuario) {
        EnvioReporte envio = registroEnvioBuro.obtener(idEnvio);
        if (!envio.estado().enCurso()) {
            return envio;
        }
        return registroEnvioBuro.confirmar(idEnvio, buroRestClient.consultar(envio.idCarga()), usuario);
    }

    @Override
    public Page<EnvioReporte> listarEnvios(Pageable paginacion) {
        return registroEnvioBuro.listar(paginacion);
    }

    private Registro registroDeFotografia(OperacionFotografiada foto, OperacionReporte operacion) {
        EstadoBuro estado = EstadoBuro.desde(foto.estadoCartera());
        BigDecimal castigado = BigDecimal.ZERO;
        if (estado == EstadoBuro.CASTIGADA) {
            castigado = operacion.montoCastigado() == null ? foto.saldoCapital() : operacion.montoCastigado();
        }
        return new Registro(operacion, estado, foto.saldoCapital(), estado == EstadoBuro.VIGENTE ? 0 : foto.diasMora(), castigado);
    }

    private ResumenReporte resumir(List<Registro> registros) {
        Map<EstadoBuro, Long> cantidades = registros.stream()
                .collect(Collectors.groupingBy(Registro::estado, Collectors.counting()));
        return new ResumenReporte(registros.size(), cantidad(cantidades, EstadoBuro.VIGENTE),
                cantidad(cantidades, EstadoBuro.VENCIDA), cantidad(cantidades, EstadoBuro.CASTIGADA),
                cantidad(cantidades, EstadoBuro.CANCELADA),
                registros.stream().map(Registro::saldo).reduce(BigDecimal.ZERO, BigDecimal::add).setScale(2, RoundingMode.HALF_UP),
                registros.stream().map(Registro::castigado).reduce(BigDecimal.ZERO, BigDecimal::add).setScale(2, RoundingMode.HALF_UP));
    }

    private int cantidad(Map<EstadoBuro, Long> cantidades, EstadoBuro estado) {
        return cantidades.getOrDefault(estado, 0L).intValue();
    }

    private String linea(Registro registro) {
        OperacionReporte operacion = registro.operacion();
        return String.join("|", TIPO_IDENTIFICACION, operacion.cedulaCliente(), entidad, operacion.numeroOperacion(),
                TIPO_CREDITO, registro.estado().name(), String.valueOf(operacion.fechaDesembolso()),
                monto(operacion.montoAprobado()), monto(registro.saldo()), String.valueOf(registro.diasMora()),
                monto(registro.castigado()),
                registro.estado() == EstadoBuro.CANCELADA ? operacion.fechaCancelacion().toString() : "");
    }

    private String monto(BigDecimal valor) {
        return valor.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }

    private record Registro(OperacionReporte operacion, EstadoBuro estado, BigDecimal saldo, int diasMora,
            BigDecimal castigado) {
    }

    private enum EstadoBuro {
        VIGENTE, VENCIDA, CASTIGADA, CANCELADA;

        static EstadoBuro desde(EstadoCartera estado) {
            return switch (estado) {
                case POR_VENCER -> VIGENTE;
                case VENCIDA, EN_LITIGIO -> VENCIDA;
                case CASTIGADA -> CASTIGADA;
                case CANCELADA -> CANCELADA;
            };
        }
    }
}
