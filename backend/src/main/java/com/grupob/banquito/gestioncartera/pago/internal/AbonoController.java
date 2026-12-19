package com.grupob.banquito.gestioncartera.pago.internal;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "Abonos extraordinarios", description = "Abono a capital con recálculo de la tabla (RF-08)")
public class AbonoController {

    private final AbonoService abonoService;

    public AbonoController(AbonoService abonoService) {
        this.abonoService = abonoService;
    }

    @PostMapping("/api/analista/operaciones/{numeroOperacion}/abonos")
    @Operation(summary = "Registra un abono extraordinario y muestra la tabla antes y después")
    public ResponseEntity<RespuestaAbono> registrar(@RequestHeader("X-Identificacion") String cedulaAnalista,
            @PathVariable String numeroOperacion, @Valid @RequestBody PeticionRegistrarAbono peticion) {
        RespuestaAbono respuesta = abonoService.registrar(numeroOperacion, peticion, cedulaAnalista);
        return ResponseEntity.status(respuesta.pago().repetido() ? HttpStatus.OK : HttpStatus.CREATED).body(respuesta);
    }
}
