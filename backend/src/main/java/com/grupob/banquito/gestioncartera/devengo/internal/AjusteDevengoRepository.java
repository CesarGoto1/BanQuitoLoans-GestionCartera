package com.grupob.banquito.gestioncartera.devengo.internal;

import org.springframework.data.jpa.repository.JpaRepository;

public interface AjusteDevengoRepository extends JpaRepository<AjusteDevengo, Integer> {

    boolean existsByIdCuota(Integer idCuota);
}
