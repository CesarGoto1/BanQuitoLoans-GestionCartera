package com.grupob.banquito.gestioncartera.desembolso.internal;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InstruccionDesembolsoRepository extends JpaRepository<InstruccionDesembolso, Integer> {

    Optional<InstruccionDesembolso> findByIdOperacion(Integer idOperacion);
}
