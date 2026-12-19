package com.grupob.banquito.gestioncartera.devengo.internal;

import java.math.BigDecimal;
import java.time.LocalDate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface DevengoDiarioRepository extends JpaRepository<DevengoDiario, Integer> {

    boolean existsByIdOperacionAndFechaDevengo(Integer idOperacion, LocalDate fechaDevengo);

    @Query("select coalesce(sum(d.interesDevengado), 0) from DevengoDiario d "
            + "where d.idOperacion = :idOperacion and d.fechaDevengo > :desde and d.fechaDevengo <= :hasta")
    BigDecimal sumarInteresDelPeriodo(Integer idOperacion, LocalDate desde, LocalDate hasta);
}
