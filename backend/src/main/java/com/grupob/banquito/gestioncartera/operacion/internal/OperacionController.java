package com.grupob.banquito.gestioncartera.operacion.internal;

import com.grupob.banquito.gestioncartera.operacion.DatosOperacion;
import com.grupob.banquito.gestioncartera.operacion.OperacionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/operaciones")
@Tag(name = "Mis operaciones", description = "Consulta de operaciones y tabla de amortización del cliente (RF-07, RF-10)")
public class OperacionController {

    private static final String CABECERA_IDENTIFICACION = "X-Identificacion";

    private final OperacionService operacionService;

    public OperacionController(OperacionService operacionService) {
        this.operacionService = operacionService;
    }

    @GetMapping
    @Operation(summary = "Lista las operaciones del cliente que inició sesión")
    public Page<RespuestaOperacion> listar(@RequestHeader(CABECERA_IDENTIFICACION) String cedula, Pageable paginacion) {
        return operacionService.listarDelCliente(cedula, paginacion).map(RespuestaOperacion::desde);
    }

    @GetMapping("/{numeroOperacion}")
    @Operation(summary = "Obtiene el detalle y el saldo de una operación del cliente")
    public RespuestaOperacion obtener(@RequestHeader(CABECERA_IDENTIFICACION) String cedula, @PathVariable String numeroOperacion) {
        return RespuestaOperacion.desde(operacionService.obtenerDelCliente(numeroOperacion, cedula));
    }

    @GetMapping("/{numeroOperacion}/cuotas")
    @Operation(summary = "Obtiene la tabla de amortización vigente de una operación del cliente")
    public List<RespuestaCuota> listarCuotas(@RequestHeader(CABECERA_IDENTIFICACION) String cedula, @PathVariable String numeroOperacion) {
        DatosOperacion operacion = operacionService.obtenerDelCliente(numeroOperacion, cedula);
        return operacionService.listarCuotas(operacion.idOperacion()).stream().map(RespuestaCuota::desde).toList();
    }
}
