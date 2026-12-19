package com.grupob.banquito.gestioncartera.pago.internal;

import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PagoRepository extends JpaRepository<Pago, Integer> {

    Optional<Pago> findByClaveIdempotencia(String claveIdempotencia);

    Page<Pago> findByIdOperacionOrderByIdPagoDesc(Integer idOperacion, Pageable paginacion);
}
