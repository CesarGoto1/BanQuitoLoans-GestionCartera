package com.grupob.banquito.gestioncartera.pago.internal;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "Cancelación anticipada", description = "Liquidación y cancelación total de una operación (RF-09)")
public class CancelacionController {

    private final CancelacionService cancelacionService;

    public CancelacionController(CancelacionService cancelacionService) {
        this.cancelacionService = cancelacionService;
    }

    @GetMapping("/api/analista/operaciones/{numeroOperacion}/cancelacion")
    @Operation(summary = "Consulta el valor de cancelación de la operación a la fecha de negocio")
    public ResponseEntity<RespuestaLiquidacion> consultar(@PathVariable String numeroOperacion) {
        return ResponseEntity.ok(cancelacionService.consultar(numeroOperacion));
    }

    @PostMapping("/api/analista/operaciones/{numeroOperacion}/cancelacion")
    @Operation(summary = "Confirma la cancelación anticipada con el valor liquidado")
    public ResponseEntity<RespuestaCancelacion> cancelar(@RequestHeader("X-Identificacion") String cedulaAnalista,
            @PathVariable String numeroOperacion, @Valid @RequestBody PeticionCancelarOperacion peticion) {
        RespuestaCancelacion respuesta = cancelacionService.cancelar(numeroOperacion, peticion, cedulaAnalista);
        return ResponseEntity.status(respuesta.pago().repetido() ? HttpStatus.OK : HttpStatus.CREATED).body(respuesta);
    }
}
