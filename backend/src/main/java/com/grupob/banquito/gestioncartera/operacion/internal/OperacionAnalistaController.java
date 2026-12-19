package com.grupob.banquito.gestioncartera.operacion.internal;

import com.grupob.banquito.gestioncartera.operacion.DatosOperacion;
import com.grupob.banquito.gestioncartera.operacion.EstadoCartera;
import com.grupob.banquito.gestioncartera.operacion.OperacionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/analista/operaciones")
@Tag(name = "Operaciones (analista)", description = "Consulta de operaciones de crédito para el analista (RF-10)")
public class OperacionAnalistaController {

    private final OperacionService operacionService;

    public OperacionAnalistaController(OperacionService operacionService) {
        this.operacionService = operacionService;
    }

    @GetMapping
    @Operation(summary = "Busca operaciones por cédula del cliente y estado de cartera")
    public Page<RespuestaOperacion> buscar(@RequestParam(required = false) String cedula,
            @RequestParam(required = false) EstadoCartera estado, Pageable paginacion) {
        return operacionService.buscar(cedula, estado, paginacion).map(RespuestaOperacion::desde);
    }

    @GetMapping("/{numeroOperacion}")
    @Operation(summary = "Obtiene el detalle y el saldo de una operación")
    public RespuestaOperacion obtener(@PathVariable String numeroOperacion) {
        return RespuestaOperacion.desde(operacionService.obtenerPorNumero(numeroOperacion));
    }

    @GetMapping("/{numeroOperacion}/cuotas")
    @Operation(summary = "Obtiene la tabla de amortización vigente de una operación")
    public List<RespuestaCuota> listarCuotas(@PathVariable String numeroOperacion) {
        DatosOperacion operacion = operacionService.obtenerPorNumero(numeroOperacion);
        return operacionService.listarCuotas(operacion.idOperacion()).stream().map(RespuestaCuota::desde).toList();
    }
}
