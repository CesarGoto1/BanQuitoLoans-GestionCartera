package com.grupob.banquito.gestioncartera.reporteburo.internal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.grupob.banquito.gestioncartera.fotografia.FotografiaDia;
import com.grupob.banquito.gestioncartera.fotografia.FotografiaService;
import com.grupob.banquito.gestioncartera.fotografia.OperacionFotografiada;
import com.grupob.banquito.gestioncartera.operacion.EstadoCartera;
import com.grupob.banquito.gestioncartera.operacion.OperacionReporte;
import com.grupob.banquito.gestioncartera.operacion.OperacionService;
import com.grupob.banquito.gestioncartera.operacion.SistemaAmortizacion;
import com.grupob.banquito.gestioncartera.reporteburo.BuroNoDisponibleException;
import com.grupob.banquito.gestioncartera.reporteburo.EnvioReporte;
import com.grupob.banquito.gestioncartera.reporteburo.EnvioReporte.RegistroRechazado;
import com.grupob.banquito.gestioncartera.reporteburo.EstadoEnvio;
import com.grupob.banquito.gestioncartera.reporteburo.ReporteBuro;
import com.grupob.banquito.gestioncartera.reporteburo.ReporteNoDisponibleException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ReporteBuroServiceImplTest {

    private static final YearMonth NOVIEMBRE = YearMonth.of(2026, 11);
    private static final LocalDate CORTE = LocalDate.of(2026, 11, 30);

    private final FotografiaService fotografiaService = mock(FotografiaService.class);
    private final OperacionService operacionService = mock(OperacionService.class);
    private final BuroRestClient buro = mock(BuroRestClient.class);
    private final EnvioReporteBuroRepository repositorio = mock(EnvioReporteBuroRepository.class);
    private final RegistroEnvioBuro registro = new RegistroEnvioBuro(repositorio);
    private final ReporteBuroServiceImpl servicio = new ReporteBuroServiceImpl(fotografiaService, operacionService, buro,
            registro, "BANCO_GRUPO_B");

    @BeforeEach
    void prepararCartera() {
        when(fotografiaService.consultar(CORTE)).thenReturn(new FotografiaDia(CORTE, true, List.of(
                foto(1, EstadoCartera.POR_VENCER, 2, "1874.52"),
                foto(2, EstadoCartera.VENCIDA, 28, "4120.18"),
                foto(3, EstadoCartera.EN_LITIGIO, 130, "900.00"),
                foto(4, EstadoCartera.CASTIGADA, 210, "350.00"))));
        when(operacionService.listarParaReporte(anyCollection())).thenReturn(List.of(
                operacion(1, null, null), operacion(2, LocalDate.of(2026, 12, 3), null), operacion(3, null, null),
                operacion(4, null, "600.00")));
        when(operacionService.listarCanceladas(LocalDate.of(2026, 11, 1), CORTE))
                .thenReturn(List.of(operacion(5, LocalDate.of(2026, 11, 15), null)));
        when(repositorio.save(any())).thenAnswer(invocacion -> invocacion.getArgument(0));
    }

    @Test
    void generaElArchivoConElFormatoDelContrato() {
        ReporteBuro reporte = servicio.generar(NOVIEMBRE);

        assertThat(reporte.nombreArchivo()).isEqualTo("BURO_202611_BANCO_GRUPO_B.txt");
        assertThat(reporte.contenido()).isEqualTo("""
                CEDULA|1700000001|BANCO_GRUPO_B|OP-2026-000001|CONSUMO|VIGENTE|2026-06-30|5000.00|1874.52|0|0.00|
                CEDULA|1700000002|BANCO_GRUPO_B|OP-2026-000002|CONSUMO|VENCIDA|2026-06-30|5000.00|4120.18|28|0.00|
                CEDULA|1700000003|BANCO_GRUPO_B|OP-2026-000003|CONSUMO|VENCIDA|2026-06-30|5000.00|900.00|130|0.00|
                CEDULA|1700000004|BANCO_GRUPO_B|OP-2026-000004|CONSUMO|CASTIGADA|2026-06-30|5000.00|350.00|210|600.00|
                CEDULA|1700000005|BANCO_GRUPO_B|OP-2026-000005|CONSUMO|CANCELADA|2026-06-30|5000.00|0.00|0|0.00|2026-11-15
                """);
    }

    @Test
    void resumeLasOperacionesDelMes() {
        ReporteBuro.ResumenReporte resumen = servicio.generar(NOVIEMBRE).resumen();

        assertThat(resumen.registros()).isEqualTo(5);
        assertThat(resumen.vigentes()).isEqualTo(1);
        assertThat(resumen.vencidas()).isEqualTo(2);
        assertThat(resumen.castigadas()).isEqualTo(1);
        assertThat(resumen.canceladas()).isEqualTo(1);
        assertThat(resumen.saldoPendiente()).isEqualByComparingTo("7244.70");
        assertThat(resumen.montoCastigado()).isEqualByComparingTo("600.00");
    }

    @Test
    void noGeneraUnMesSinCierreDelUltimoDia() {
        LocalDate diciembre = LocalDate.of(2026, 12, 31);
        when(fotografiaService.consultar(diciembre)).thenReturn(new FotografiaDia(diciembre, false, List.of()));

        assertThatThrownBy(() -> servicio.enviar(YearMonth.of(2026, 12), "1799999901"))
                .isInstanceOf(ReporteNoDisponibleException.class)
                .hasMessageContaining("31/12/2026");
        verify(buro, never()).cargar(anyString(), anyString());
    }

    @Test
    void registraElEnvioYLosRechazosQueInformaElBuro() {
        when(buro.cargar(anyString(), anyString())).thenReturn(new CargaBuro("CAR-1", EstadoEnvio.PROCESADA_CON_ERRORES, 4, 1,
                List.of(new RegistroRechazado(3, "Entidad distinta a la del archivo"))));

        EnvioReporte envio = servicio.enviar(NOVIEMBRE, "1799999901");

        assertThat(envio.estado()).isEqualTo(EstadoEnvio.PROCESADA_CON_ERRORES);
        assertThat(envio.registros()).isEqualTo(5);
        assertThat(envio.aceptados()).isEqualTo(4);
        assertThat(envio.usuario()).isEqualTo("1799999901");
        assertThat(envio.detalleRechazados()).singleElement().extracting(RegistroRechazado::linea).isEqualTo(3);
    }

    @Test
    void dejaConstanciaCuandoElBuroNoResponde() {
        when(buro.cargar(anyString(), anyString())).thenThrow(new BuroNoDisponibleException("El Buró no respondió."));

        EnvioReporte envio = servicio.enviar(NOVIEMBRE, "1799999901");

        assertThat(envio.estado()).isEqualTo(EstadoEnvio.NO_ENVIADA);
        assertThat(envio.mensaje()).isEqualTo("El Buró no respondió.");
        assertThat(envio.idCarga()).isNull();
    }

    private OperacionFotografiada foto(int id, EstadoCartera estado, int diasMora, String saldo) {
        return new OperacionFotografiada(id, "OP-2026-00000" + id, id, "MORA_1", estado, diasMora, new BigDecimal(saldo),
                BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, new BigDecimal("5000.00"), 24, SistemaAmortizacion.FRANCES);
    }

    private OperacionReporte operacion(int id, LocalDate cancelacion, String castigado) {
        return new OperacionReporte(id, "OP-2026-00000" + id, "170000000" + id, new BigDecimal("5000"),
                LocalDate.of(2026, 6, 30), cancelacion, castigado == null ? null : new BigDecimal(castigado));
    }
}
