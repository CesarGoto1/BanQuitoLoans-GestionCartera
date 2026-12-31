package com.grupob.banquito.gestioncartera.operacion.internal;

import com.grupob.banquito.gestioncartera.operacion.CorteCartera;
import com.grupob.banquito.gestioncartera.operacion.EstadoCartera;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface OperacionRepository extends JpaRepository<Operacion, Integer> {

    Optional<Operacion> findByNumeroOperacion(String numeroOperacion);

    Optional<Operacion> findByIdSolicitud(Integer idSolicitud);

    Page<Operacion> findByCedulaCliente(String cedulaCliente, Pageable paginacion);

    Page<Operacion> findByEstadoCartera(EstadoCartera estadoCartera, Pageable paginacion);

    Page<Operacion> findByCedulaClienteAndEstadoCartera(String cedulaCliente, EstadoCartera estadoCartera, Pageable paginacion);

    List<Operacion> findByEstadoCarteraNotOrderByIdOperacion(EstadoCartera estadoCartera);

    List<Operacion> findByEstadoCarteraInAndFechaDesembolsoBeforeOrderByIdOperacion(Collection<EstadoCartera> estados, LocalDate fecha);

    List<Operacion> findByEstadoCarteraAndFechaCancelacionBetweenOrderByIdOperacion(EstadoCartera estadoCartera, LocalDate desde, LocalDate hasta);

    @Query("select new com.grupob.banquito.gestioncartera.operacion.CorteCartera(o.estadoCartera, count(o), sum(o.saldoCapital)) "
            + "from Operacion o group by o.estadoCartera order by o.estadoCartera")
    List<CorteCartera> obtenerCorte();

    @Query("select max(o.diasMora) from Operacion o where o.cedulaCliente = :cedulaCliente "
            + "and o.estadoCartera <> com.grupob.banquito.gestioncartera.operacion.EstadoCartera.CANCELADA "
            + "and o.diasMora > 0")
    Optional<Integer> obtenerDiasMoraMaximo(@Param("cedulaCliente") String cedulaCliente);
}
