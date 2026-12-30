package com.grupob.banquito.gestioncartera.devengo.internal;

import com.grupob.banquito.gestioncartera.devengo.InteresAcumulado;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface DevengoDiarioRepository extends JpaRepository<DevengoDiario, Integer> {

    boolean existsByIdOperacionAndFechaDevengo(Integer idOperacion, LocalDate fechaDevengo);

    @Query("select coalesce(sum(d.interesDevengado), 0) from DevengoDiario d "
            + "where d.idOperacion = :idOperacion and d.fechaDevengo > :desde and d.fechaDevengo <= :hasta")
    BigDecimal sumarInteresDelPeriodo(Integer idOperacion, LocalDate desde, LocalDate hasta);

    @Query("select d.idOperacion from DevengoDiario d where d.fechaDevengo = :fechaDevengo")
    Set<Integer> listarOperacionesDevengadas(LocalDate fechaDevengo);

    @Query("select new com.grupob.banquito.gestioncartera.devengo.InteresAcumulado(d.idOperacion, sum(d.interesDevengado)) "
            + "from DevengoDiario d where d.fechaDevengo <= :fecha group by d.idOperacion")
    List<InteresAcumulado> listarInteresAcumulado(LocalDate fecha);
}
