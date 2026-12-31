package com.grupob.banquito.gestioncartera.reporteburo.internal;

import com.grupob.banquito.gestioncartera.reporteburo.BuroNoDisponibleException;
import com.grupob.banquito.gestioncartera.reporteburo.EnvioNoEncontradoException;
import com.grupob.banquito.gestioncartera.reporteburo.ReporteNoDisponibleException;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@Order(Ordered.HIGHEST_PRECEDENCE)
@RestControllerAdvice(basePackages = "com.grupob.banquito.gestioncartera.reporteburo")
public class ManejadorExcepcionReporteBuro {

    @ExceptionHandler(ReporteNoDisponibleException.class)
    public ProblemDetail manejarReporteNoDisponible(ReporteNoDisponibleException excepcion) {
        return problema(HttpStatus.CONFLICT, "Reporte no disponible", excepcion.getMessage());
    }

    @ExceptionHandler(EnvioNoEncontradoException.class)
    public ProblemDetail manejarEnvioNoEncontrado(EnvioNoEncontradoException excepcion) {
        return problema(HttpStatus.NOT_FOUND, "Envío no encontrado", excepcion.getMessage());
    }

    @ExceptionHandler(BuroNoDisponibleException.class)
    public ProblemDetail manejarBuroNoDisponible(BuroNoDisponibleException excepcion) {
        return problema(HttpStatus.SERVICE_UNAVAILABLE, "Buró no disponible", excepcion.getMessage());
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ProblemDetail manejarTipoInvalido(MethodArgumentTypeMismatchException excepcion) {
        return problema(HttpStatus.BAD_REQUEST, "Datos no válidos", "El valor de " + excepcion.getName() + " no es válido.");
    }

    private ProblemDetail problema(HttpStatus estado, String titulo, String detalle) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(estado, detalle);
        problema.setTitle(titulo);
        return problema;
    }
}
