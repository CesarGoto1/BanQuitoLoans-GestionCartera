package com.grupob.banquito.gestioncartera.pago;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface PagoService {

    ResultadoPago aplicarPago(PagoRecibido pagoRecibido);

    Page<ResultadoPago> listarPagos(Integer idOperacion, Pageable paginacion);
}
