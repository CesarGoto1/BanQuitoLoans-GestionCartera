package com.grupob.banquito.gestioncartera.operacion.internal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.grupob.banquito.gestioncartera.contabilidad.RegistroContableService;
import com.grupob.banquito.gestioncartera.contabilidad.SolucionSaludContable;
import com.grupob.banquito.gestioncartera.operacion.DatosOperacion;
import com.grupob.banquito.gestioncartera.operacion.EstadoCartera;
import com.grupob.banquito.gestioncartera.operacion.EstadoCuota;
import com.grupob.banquito.gestioncartera.operacion.OperacionNoPermitidaException;
import com.grupob.banquito.gestioncartera.operacion.SistemaAmortizacion;
import com.grupob.banquito.gestioncartera.parametro.ParametroService;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;

/** Refinanciamiento (RF-28, RN-41 a RN-43) y reestructuración (RF-29, RN-44 a RN-46). */
class SolucionesSaludOperacionTest {

    private static final int ID = 2;
    private static final int ID_SOLICITUD_NUEVA = 900_000_002;
    private static final LocalDate DESEMBOLSO = LocalDate.of(2026, 9, 30);
    private static final LocalDate FECHA = LocalDate.of(2026, 11, 1);
    private static final String USUARIO = "1799999901";

    private final OperacionRepository operaciones = mock(OperacionRepository.class);
    private final CuotaRepository cuotaRepository = mock(CuotaRepository.class);
    private final CambioEstadoOperacionRepository cambios = mock(CambioEstadoOperacionRepository.class);
    private final RegistroAutorizacion autorizaciones = mock(RegistroAutorizacion.class);
    private final RegistroContableService contabilidad = mock(RegistroContableService.class);
    private final CalculadoraAmortizacion calculadora = new CalculadoraAmortizacion();
    private final OperacionServiceImpl servicio = new OperacionServiceImpl(operaciones, cuotaRepository, cambios, calculadora,
            mock(ParametroService.class), autorizaciones, contabilidad);

    private final List<Cuota> guardadas = new ArrayList<>();
    private final List<CambioEstadoOperacion> cambiosGuardados = new ArrayList<>();
    private Operacion operacion;
    private List<Cuota> cuotas;

    @BeforeEach
    void preparar() {
        operacion = operacionVencida();
        cuotas = tablaOriginal(operacion);
        when(operaciones.findById(ID)).thenReturn(Optional.of(operacion));
        when(operaciones.findByIdSolicitud(ID_SOLICITUD_NUEVA)).thenReturn(Optional.empty());
        when(operaciones.save(any(Operacion.class))).thenAnswer(llamada -> llamada.getArgument(0));
        when(cuotaRepository.findByOperacionIdOperacionOrderByNumeroCuota(ID)).thenReturn(cuotas);
        when(cuotaRepository.saveAll(any())).thenAnswer(llamada -> {
            Iterable<Cuota> nuevas = llamada.getArgument(0);
            nuevas.forEach(guardadas::add);
            return new ArrayList<>(guardadas);
        });
        when(cambios.save(any(CambioEstadoOperacion.class))).thenAnswer(llamada -> {
            cambiosGuardados.add(llamada.getArgument(0));
            return llamada.getArgument(0);
        });
    }

    @Test
    void refinanciarCancelaLaOperacionOriginalYSusCuotasPendientes() {
        servicio.refinanciar(ID, 36, FECHA, USUARIO);

        assertThat(operacion.getEstadoCartera()).isEqualTo(EstadoCartera.CANCELADA);
        assertThat(operacion.getSaldoCapital()).isEqualByComparingTo("0");
        assertThat(operacion.getDiasMora()).isZero();
        assertThat(operacion.getFechaCancelacion()).isEqualTo(FECHA);
        assertThat(cuotas).allMatch(cuota -> cuota.getEstadoCuota() == EstadoCuota.CANCELADA);
        assertThat(cambiosGuardados.getFirst().getIdMotivo()).isEqualTo("REFINANCIAMIENTO");
        assertThat(cambiosGuardados.getFirst().getUsuarioCreacion()).isEqualTo(USUARIO);
    }

    @Test
    void refinanciarCreaElCreditoPorElCapitalMasLosCargosVencidosNoPagados() {
        // Pago inicial de 91,15 ya aplicado: seguro 6,00 e interés 85,15 de la cuota 1.
        cuotas.getFirst().setSeguroPagado(new BigDecimal("6.00"));
        cuotas.getFirst().setInteresPagado(new BigDecimal("85.15"));
        cuotas.getFirst().setEstadoCuota(EstadoCuota.PAGO_PARCIAL);

        DatosOperacion nueva = servicio.refinanciar(ID, 36, FECHA, USUARIO);

        assertThat(nueva.montoAprobado()).isEqualByComparingTo("10044.88");
        assertThat(nueva.saldoCapital()).isEqualByComparingTo("10044.88");
        assertThat(nueva.idSolicitud()).isEqualTo(ID_SOLICITUD_NUEVA);
        assertThat(nueva.plazoMeses()).isEqualTo(36);
        assertThat(nueva.estadoCartera()).isEqualTo(EstadoCartera.POR_VENCER);
        assertThat(guardadas).hasSize(36);
        assertThat(sumaCapital(guardadas)).isEqualByComparingTo("10044.88");
        assertThat(guardadas.getFirst().getFechaVencimiento()).isEqualTo(LocalDate.of(2026, 12, 1));
        verify(autorizaciones).registrar(any(), any());
    }

    @Test
    void refinanciarNoVuelveACobrarSolca() {
        DatosOperacion nueva = servicio.refinanciar(ID, 36, FECHA, USUARIO);

        assertThat(nueva.contribucionSolca()).isEqualByComparingTo("0");
        assertThat(nueva.montoNeto()).isEqualByComparingTo(nueva.montoAprobado());
    }

    @Test
    void refinanciarIncluyeLaMoraPendienteTruncadaAlCentavo() {
        cuotas.getFirst().setMoraAcumulada(new BigDecimal("3.3399"));
        cuotas.getFirst().setMoraPagada(new BigDecimal("1.00"));

        DatosOperacion nueva = servicio.refinanciar(ID, 36, FECHA, USUARIO);

        // 10000,00 + interés 130,03 + seguro 6,00 + mora 2,33
        assertThat(nueva.montoAprobado()).isEqualByComparingTo("10138.36");
    }

    @Test
    void repetirElRefinanciamientoDevuelveLaMismaOperacion() {
        Operacion yaCreada = operacionVencida();
        yaCreada.setIdOperacion(7);
        when(operaciones.findByIdSolicitud(ID_SOLICITUD_NUEVA)).thenReturn(Optional.of(yaCreada));

        assertThat(servicio.refinanciar(ID, 36, FECHA, USUARIO).idOperacion()).isEqualTo(7);

        verify(operaciones, never()).save(any());
        assertThat(guardadas).isEmpty();
    }

    @ParameterizedTest
    @ValueSource(ints = {5, 61})
    void refinanciarRechazaPlazosFueraDe6A60Meses(int plazo) {
        assertThatThrownBy(() -> servicio.refinanciar(ID, plazo, FECHA, USUARIO)).isInstanceOf(OperacionNoPermitidaException.class);
        verificarSinCambios();
    }

    @ParameterizedTest
    @EnumSource(value = EstadoCartera.class, names = {"CASTIGADA", "CANCELADA"})
    void noSeRefinanciaNiReestructuraUnaOperacionCastigadaOCancelada(EstadoCartera estado) {
        operacion.setEstadoCartera(estado);

        assertThatThrownBy(() -> servicio.refinanciar(ID, 36, FECHA, USUARIO)).isInstanceOf(OperacionNoPermitidaException.class);
        assertThatThrownBy(() -> servicio.reestructurar(ID, 18, 2, "motivo", FECHA, USUARIO))
                .isInstanceOf(OperacionNoPermitidaException.class);
        assertThat(guardadas).isEmpty();
    }

    @Test
    void reestructurarMantieneLaOperacionYLaDejaAlDia() {
        DatosOperacion resultado = servicio.reestructurar(ID, 18, 2, "Desempleo temporal", FECHA, USUARIO);

        assertThat(resultado.idOperacion()).isEqualTo(ID);
        assertThat(resultado.estadoCartera()).isEqualTo(EstadoCartera.POR_VENCER);
        assertThat(resultado.diasMora()).isZero();
        assertThat(resultado.plazoMeses()).isEqualTo(20);
        assertThat(resultado.saldoCapital()).isEqualByComparingTo("10136.03");
        verify(operaciones, never()).save(any());
        assertThat(cambiosGuardados).singleElement()
                .satisfies(cambio -> assertThat(cambio.getIdMotivo()).isEqualTo("REESTRUCTURACION"));
    }

    @Test
    void enLosMesesDeGraciaParcialNoSeCobraCapital() {
        servicio.reestructurar(ID, 18, 2, "Desempleo temporal", FECHA, USUARIO);

        assertThat(guardadas).hasSize(20);
        assertThat(guardadas.subList(0, 2)).allSatisfy(cuota -> {
            assertThat(cuota.getValorCapital()).isEqualByComparingTo("0");
            assertThat(cuota.getValorInteres()).isEqualByComparingTo("131.80");
            assertThat(cuota.getValorSeguro()).isEqualByComparingTo("6.00");
            assertThat(cuota.getSaldoCapitalPosterior()).isEqualByComparingTo("10136.03");
        });
        assertThat(guardadas.get(2).getValorCapital()).isEqualByComparingTo("503.42");
        assertThat(sumaCapital(guardadas)).isEqualByComparingTo("10136.03");
        assertThat(guardadas.getLast().getSaldoCapitalPosterior()).isEqualByComparingTo("0");
    }

    @Test
    void lasCuotasNuevasContinuanLaNumeracionConVencimientosMensuales() {
        servicio.reestructurar(ID, 18, 2, "Desempleo temporal", FECHA, USUARIO);

        for (int posicion = 0; posicion < guardadas.size(); posicion++) {
            assertThat(guardadas.get(posicion).getNumeroCuota()).isEqualTo(13 + posicion);
            assertThat(guardadas.get(posicion).getFechaVencimiento()).isEqualTo(FECHA.plusMonths(posicion + 1L));
        }
    }

    @Test
    void reestructurarConservaLasCuotasPagadasYLasCuentaEnElPlazo() {
        cuotas.getFirst().setEstadoCuota(EstadoCuota.PAGADA);
        operacion.setSaldoCapital(new BigDecimal("9224.59"));

        DatosOperacion resultado = servicio.reestructurar(ID, 12, 0, "Ajuste de plazo", FECHA, USUARIO);

        assertThat(cuotas.getFirst().getEstadoCuota()).isEqualTo(EstadoCuota.PAGADA);
        assertThat(cuotas.subList(1, 12)).allMatch(cuota -> cuota.getEstadoCuota() == EstadoCuota.CANCELADA);
        assertThat(resultado.plazoMeses()).isEqualTo(13);
        assertThat(resultado.saldoCapital()).isEqualByComparingTo("9224.59");
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 4})
    void reestructurarRechazaUnaGraciaFueraDe0A3Meses(int gracia) {
        assertThatThrownBy(() -> servicio.reestructurar(ID, 18, gracia, "motivo", FECHA, USUARIO))
                .isInstanceOf(OperacionNoPermitidaException.class).hasMessageContaining("gracia");
        verificarSinCambios();
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 3, 59})
    void reestructurarRechazaPlazosInvalidos(int plazoRestante) {
        assertThatThrownBy(() -> servicio.reestructurar(ID, plazoRestante, 2, "motivo", FECHA, USUARIO))
                .isInstanceOf(OperacionNoPermitidaException.class).hasMessageContaining("plazo");
        verificarSinCambios();
    }

    @Test
    void refinanciarEnviaElAsientoConLaDeudaQueSeTraslada() {
        cuotas.getFirst().setMoraAcumulada(new BigDecimal("2.3399"));

        DatosOperacion nueva = servicio.refinanciar(ID, 36, FECHA, USUARIO);

        SolucionSaludContable asiento = capturarAsiento();
        assertThat(asiento.clave()).isEqualTo("REF-OP-2026-800105");
        assertThat(asiento.idOperacion()).isEqualTo(ID);
        assertThat(asiento.estadoAnterior()).isEqualTo("VENCIDA");
        assertThat(asiento.capitalAnterior()).isEqualByComparingTo("10000.00");
        assertThat(asiento.interes()).isEqualByComparingTo("130.03");
        assertThat(asiento.mora()).isEqualByComparingTo("2.33");
        assertThat(asiento.seguro()).isEqualByComparingTo("6.00");
        assertThat(total(asiento)).isEqualByComparingTo(nueva.saldoCapital());
    }

    @Test
    void reestructurarEnviaElAsientoConUnaClavePorReestructuracion() {
        DatosOperacion resultado = servicio.reestructurar(ID, 18, 2, "Desempleo temporal", FECHA, USUARIO);

        SolucionSaludContable asiento = capturarAsiento();
        assertThat(asiento.clave()).isEqualTo("REE-OP-2026-800105-13");
        assertThat(asiento.estadoAnterior()).isEqualTo("VENCIDA");
        assertThat(total(asiento)).isEqualByComparingTo(resultado.saldoCapital());
    }

    @Test
    void sinCargosVencidosNiCambioDeEstadoNoHayAsiento() {
        operacion.setEstadoCartera(EstadoCartera.POR_VENCER);

        servicio.reestructurar(ID, 18, 0, "Ajuste de plazo", LocalDate.of(2026, 10, 15), USUARIO);

        verify(contabilidad, never()).registrarSolucionSalud(any());
    }

    private SolucionSaludContable capturarAsiento() {
        ArgumentCaptor<SolucionSaludContable> captor = ArgumentCaptor.forClass(SolucionSaludContable.class);
        verify(contabilidad).registrarSolucionSalud(captor.capture());
        return captor.getValue();
    }

    private BigDecimal total(SolucionSaludContable asiento) {
        return asiento.capitalAnterior().add(asiento.interes()).add(asiento.mora()).add(asiento.seguro());
    }

    private void verificarSinCambios() {
        verify(contabilidad, never()).registrarSolucionSalud(any());
        assertThat(guardadas).isEmpty();
        assertThat(cambiosGuardados).isEmpty();
        assertThat(cuotas).allMatch(cuota -> cuota.getEstadoCuota() == EstadoCuota.PENDIENTE);
        assertThat(operacion.getEstadoCartera()).isEqualTo(EstadoCartera.VENCIDA);
        assertThat(operacion.getSaldoCapital()).isEqualByComparingTo("10000.00");
    }

    private BigDecimal sumaCapital(List<Cuota> tabla) {
        return tabla.stream().map(Cuota::getValorCapital).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private Operacion operacionVencida() {
        Operacion nueva = new Operacion();
        nueva.setIdOperacion(ID);
        nueva.setNumeroOperacion("OP-2026-800105");
        nueva.setIdSolicitud(800_000_105);
        nueva.setIdCliente(7);
        nueva.setCedulaCliente("1761001054");
        nueva.setCuentaDestino("221761001050");
        nueva.setMontoAprobado(new BigDecimal("10000.00"));
        nueva.setPlazoMeses(12);
        nueva.setSistemaAmortizacion(SistemaAmortizacion.FRANCES);
        nueva.setTeaAsignada(new BigDecimal("0.1677"));
        nueva.setFactorSeguro(new BigDecimal("0.0006"));
        nueva.setSeguroMensual(new BigDecimal("6.00"));
        nueva.setSaldoCapital(new BigDecimal("10000.00"));
        nueva.setDiasMora(1);
        nueva.setEstadoCartera(EstadoCartera.VENCIDA);
        nueva.setFechaDesembolso(DESEMBOLSO);
        return nueva;
    }

    private List<Cuota> tablaOriginal(Operacion titular) {
        List<Cuota> tabla = new ArrayList<>();
        for (CuotaCalculada calculada : calculadora.generarTabla(titular.getMontoAprobado(), 12, SistemaAmortizacion.FRANCES,
                calculadora.calcularTasaMensual(titular.getTeaAsignada()), titular.getSeguroMensual(), DESEMBOLSO)) {
            Cuota cuota = new Cuota();
            cuota.setIdCuota(calculada.numeroCuota());
            cuota.setOperacion(titular);
            cuota.setNumeroCuota(calculada.numeroCuota());
            cuota.setFechaVencimiento(calculada.fechaVencimiento());
            cuota.setValorCapital(calculada.capital());
            cuota.setValorInteres(calculada.interes());
            cuota.setValorSeguro(calculada.seguro());
            cuota.setMoraAcumulada(BigDecimal.ZERO);
            cuota.setCapitalPagado(BigDecimal.ZERO);
            cuota.setInteresPagado(BigDecimal.ZERO);
            cuota.setSeguroPagado(BigDecimal.ZERO);
            cuota.setMoraPagada(BigDecimal.ZERO);
            cuota.setEstadoCuota(EstadoCuota.PENDIENTE);
            tabla.add(cuota);
        }
        return tabla;
    }
}
