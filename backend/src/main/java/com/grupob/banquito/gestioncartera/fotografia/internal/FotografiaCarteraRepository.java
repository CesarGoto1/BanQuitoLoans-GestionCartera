package com.grupob.banquito.gestioncartera.fotografia.internal;

import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FotografiaCarteraRepository extends JpaRepository<FotografiaCartera, Integer> {

    long countByFechaCorte(LocalDate fechaCorte);

    List<FotografiaCartera> findByFechaCorteOrderByIdOperacion(LocalDate fechaCorte);
}
