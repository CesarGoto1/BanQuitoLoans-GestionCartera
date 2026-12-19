package com.grupob.banquito.gestioncartera.pago.internal;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DetallePagoRepository extends JpaRepository<DetallePago, Integer> {

    List<DetallePago> findByPagoIdPagoOrderByIdDetallePago(Integer idPago);
}
