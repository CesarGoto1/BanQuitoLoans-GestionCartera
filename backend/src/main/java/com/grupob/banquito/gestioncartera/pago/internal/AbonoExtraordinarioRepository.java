package com.grupob.banquito.gestioncartera.pago.internal;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AbonoExtraordinarioRepository extends JpaRepository<AbonoExtraordinario, Integer> {

    Optional<AbonoExtraordinario> findByPagoIdPago(Integer idPago);
}
