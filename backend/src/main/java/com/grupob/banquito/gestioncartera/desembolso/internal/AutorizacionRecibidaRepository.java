package com.grupob.banquito.gestioncartera.desembolso.internal;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AutorizacionRecibidaRepository extends JpaRepository<AutorizacionRecibida, Integer> {

    boolean existsByUuidDecision(UUID uuidDecision);
}
