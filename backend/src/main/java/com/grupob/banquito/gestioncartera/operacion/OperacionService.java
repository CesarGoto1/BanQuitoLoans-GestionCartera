package com.grupob.banquito.gestioncartera.operacion;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface OperacionService {

    DatosOperacion crear(OperacionNueva operacionNueva, String usuario);

    Optional<DatosOperacion> buscarPorSolicitud(Integer idSolicitud);

    DatosOperacion obtener(Integer idOperacion);

    DatosOperacion obtenerPorNumero(String numeroOperacion);

    DatosOperacion obtenerDelCliente(String numeroOperacion, String cedulaCliente);

    Page<DatosOperacion> listarDelCliente(String cedulaCliente, Pageable paginacion);

    Page<DatosOperacion> buscar(String cedulaCliente, EstadoCartera estadoCartera, Pageable paginacion);

    List<DatosOperacion> listarVigentes();

    List<OperacionReporte> listarParaReporte(Collection<Integer> idsOperacion);

    List<OperacionReporte> listarCanceladas(LocalDate desde, LocalDate hasta);

    List<MoraPendiente> listarMoraPendiente();

    List<CuotaOperacion> listarCuotas(Integer idOperacion);

    List<CuotaOperacion> listarCuotasPendientes(Integer idOperacion);

    List<CuotaOperacion> listarCuotasVencidas(Integer idOperacion, LocalDate fecha);

    List<Integer> listarOperacionesConCuotasVencidas(LocalDate fecha);

    List<CuotaPorCobrar> listarCuotasPorCobrar(LocalDate fecha);

    List<DatosOperacion> listarQueDevengan(LocalDate fecha);

    List<CuotaQueVence> listarCuotasQueVencen(LocalDate fecha);

    BigDecimal calcularInteresTranscurrido(Integer idOperacion, LocalDate fecha);

    DatosOperacion aplicarMontos(Integer idOperacion, List<AplicacionCuota> aplicaciones, LocalDate fecha, String usuario);

    DatosOperacion recalcularPorAbono(Integer idOperacion, BigDecimal capitalAbonado, ModalidadAbono modalidad, LocalDate fecha, String usuario);

    DatosOperacion liquidar(Integer idOperacion, List<AplicacionCuota> aplicacionesVencidas, LocalDate fecha, String usuario);

    DatosOperacion registrarMora(Integer idOperacion, Integer diasMora, List<MoraCuota> moras, LocalDate fecha, String usuario);

    CambioEstado cambiarEstado(Integer idOperacion, EstadoCartera estadoCartera, String motivo, LocalDate fecha, String usuario);

    List<CorteCartera> obtenerCorte();

    MoraCliente consultarMoraCliente(String cedulaCliente);

    DatosOperacion reestructurar(Integer idOperacion, int plazoRestante, int graciaMeses, String motivo, LocalDate fecha, String usuario);

    DatosOperacion refinanciar(Integer idOperacionOriginal, int plazoMeses, LocalDate fecha, String usuario);
}
