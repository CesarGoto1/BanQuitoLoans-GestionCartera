package com.grupob.banquito.gestioncartera.operacion.internal;

import com.grupob.banquito.gestioncartera.operacion.EstadoCartera;
import com.grupob.banquito.gestioncartera.operacion.EstadoCuota;
import com.grupob.banquito.gestioncartera.operacion.MoraPendiente;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface CuotaRepository extends JpaRepository<Cuota, Integer> {

    List<Cuota> findByOperacionIdOperacionOrderByNumeroCuota(Integer idOperacion);

    @Query("select new com.grupob.banquito.gestioncartera.operacion.MoraPendiente(c.operacion.idOperacion, "
            + "sum(c.moraAcumulada - c.moraPagada)) from Cuota c group by c.operacion.idOperacion")
    List<MoraPendiente> listarMoraPendiente();

    List<Cuota> findByOperacionIdOperacionAndEstadoCuotaInOrderByNumeroCuota(Integer idOperacion, Collection<EstadoCuota> estados);

    List<Cuota> findByOperacionIdOperacionAndEstadoCuotaInAndFechaVencimientoBeforeOrderByNumeroCuota(
            Integer idOperacion, Collection<EstadoCuota> estados, LocalDate fecha);

    @EntityGraph(attributePaths = "operacion")
    List<Cuota> findByEstadoCuotaInAndFechaVencimientoLessThanEqualAndOperacionEstadoCarteraInOrderByOperacionIdOperacionAscNumeroCuotaAsc(
            Collection<EstadoCuota> estados, LocalDate fecha, Collection<EstadoCartera> estadosCartera);

    @EntityGraph(attributePaths = "operacion")
    List<Cuota> findByFechaVencimientoAndEstadoCuotaNotAndOperacionEstadoCarteraIn(
            LocalDate fecha, EstadoCuota estado, Collection<EstadoCartera> estadosCartera);

    Optional<Cuota> findFirstByOperacionIdOperacionAndFechaVencimientoBeforeAndEstadoCuotaNotOrderByFechaVencimientoDesc(
            Integer idOperacion, LocalDate fecha, EstadoCuota estado);

    Optional<Cuota> findFirstByOperacionIdOperacionAndFechaVencimientoLessThanEqualAndEstadoCuotaNotOrderByFechaVencimientoDesc(
            Integer idOperacion, LocalDate fecha, EstadoCuota estado);
}
