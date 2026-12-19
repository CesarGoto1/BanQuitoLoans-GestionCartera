package com.grupob.banquito.gestioncartera.pago.internal;

import com.grupob.banquito.gestioncartera.operacion.DatosOperacion;
import com.grupob.banquito.gestioncartera.operacion.OperacionService;
import com.grupob.banquito.gestioncartera.pago.PagoService;
import com.grupob.banquito.gestioncartera.pago.ResultadoPago;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "Pagos", description = "Historial de pagos de una operación con su desglose por rubro (RF-14)")
public class PagoController {

    private final PagoService pagoService;
    private final OperacionService operacionService;

    public PagoController(PagoService pagoService, OperacionService operacionService) {
        this.pagoService = pagoService;
        this.operacionService = operacionService;
    }

    @GetMapping("/api/operaciones/{numeroOperacion}/pagos")
    @Operation(summary = "Lista los pagos de una operación del cliente que inició sesión")
    public Page<ResultadoPago> listarDelCliente(@RequestHeader("X-Identificacion") String cedula, @PathVariable String numeroOperacion,
            Pageable paginacion) {
        DatosOperacion operacion = operacionService.obtenerDelCliente(numeroOperacion, cedula);
        return pagoService.listarPagos(operacion.idOperacion(), paginacion);
    }

    @GetMapping("/api/analista/operaciones/{numeroOperacion}/pagos")
    @Operation(summary = "Lista los pagos de una operación")
    public Page<ResultadoPago> listar(@PathVariable String numeroOperacion, Pageable paginacion) {
        DatosOperacion operacion = operacionService.obtenerPorNumero(numeroOperacion);
        return pagoService.listarPagos(operacion.idOperacion(), paginacion);
    }
}
