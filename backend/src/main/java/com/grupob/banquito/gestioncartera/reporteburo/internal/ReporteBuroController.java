package com.grupob.banquito.gestioncartera.reporteburo.internal;

import com.grupob.banquito.gestioncartera.reporteburo.EnvioReporte;
import com.grupob.banquito.gestioncartera.reporteburo.ReporteBuro;
import com.grupob.banquito.gestioncartera.reporteburo.ReporteBuroService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.nio.charset.StandardCharsets;
import java.time.YearMonth;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/analista/reportes-buro")
@Tag(name = "Reporte mensual al Buró (analista)", description = "Archivo mensual de obligaciones para la Superintendencia de Bancos")
public class ReporteBuroController {

    private final ReporteBuroService reporteBuroService;

    public ReporteBuroController(ReporteBuroService reporteBuroService) {
        this.reporteBuroService = reporteBuroService;
    }

    @GetMapping("/{periodo}")
    @Operation(summary = "Resumen del reporte de un mes (AAAA-MM)")
    public RespuestaReporteBuro consultar(@PathVariable @DateTimeFormat(pattern = "yyyy-MM") YearMonth periodo) {
        return RespuestaReporteBuro.desde(reporteBuroService.generar(periodo));
    }

    @GetMapping("/{periodo}/archivo")
    @Operation(summary = "Descarga el archivo BURO_AAAAMM_ENTIDAD.txt")
    public ResponseEntity<byte[]> descargar(@PathVariable @DateTimeFormat(pattern = "yyyy-MM") YearMonth periodo) {
        ReporteBuro reporte = reporteBuroService.generar(periodo);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename(reporte.nombreArchivo()).build().toString())
                .contentType(new MediaType(MediaType.TEXT_PLAIN, StandardCharsets.UTF_8))
                .body(reporte.contenido().getBytes(StandardCharsets.UTF_8));
    }

    @PostMapping("/{periodo}/envios")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Envía el reporte del mes y registra el resultado")
    public EnvioReporte enviar(@PathVariable @DateTimeFormat(pattern = "yyyy-MM") YearMonth periodo,
            @RequestHeader("X-Identificacion") String usuario) {
        return reporteBuroService.enviar(periodo, usuario);
    }

    @GetMapping("/envios")
    @Operation(summary = "Lista los envíos, del más reciente al más antiguo")
    public Page<EnvioReporte> listarEnvios(Pageable paginacion) {
        return reporteBuroService.listarEnvios(paginacion);
    }

    @PostMapping("/envios/{idEnvio}/actualizacion")
    @Operation(summary = "Consulta en el Buró el estado de un envío en curso")
    public EnvioReporte actualizar(@PathVariable Integer idEnvio, @RequestHeader("X-Identificacion") String usuario) {
        return reporteBuroService.actualizar(idEnvio, usuario);
    }
}
