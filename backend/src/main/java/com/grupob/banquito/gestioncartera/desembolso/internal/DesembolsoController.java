package com.grupob.banquito.gestioncartera.desembolso.internal;

import com.grupob.banquito.gestioncartera.desembolso.DesembolsoService;
import com.grupob.banquito.gestioncartera.desembolso.ResultadoDesembolso;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/analista/desembolsos")
@Tag(name = "Desembolsos", description = "Desembolso y activación del crédito (RF-06)")
public class DesembolsoController {

    private final DesembolsoService desembolsoService;

    public DesembolsoController(DesembolsoService desembolsoService) {
        this.desembolsoService = desembolsoService;
    }

    @PostMapping
    @Operation(summary = "Desembolsa una solicitud aprobada: crea la operación, su tabla y acredita en el Core de Cuentas")
    public ResponseEntity<ResultadoDesembolso> desembolsar(@RequestHeader("X-Identificacion") String cedulaAnalista,
            @Valid @RequestBody PeticionDesembolsar peticion) {
        ResultadoDesembolso resultado = desembolsoService.desembolsar(peticion.idSolicitud(), cedulaAnalista);
        return ResponseEntity.status(resultado.repetido() ? HttpStatus.OK : HttpStatus.CREATED).body(resultado);
    }
}
