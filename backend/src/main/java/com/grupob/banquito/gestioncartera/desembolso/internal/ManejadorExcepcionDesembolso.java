package com.grupob.banquito.gestioncartera.desembolso.internal;

import com.grupob.banquito.gestioncartera.contabilidad.ContabilidadNoDisponibleException;
import com.grupob.banquito.gestioncartera.desembolso.IntegracionNoDisponibleException;
import com.grupob.banquito.gestioncartera.desembolso.SolicitudNoDisponibleException;
import com.grupob.banquito.gestioncartera.fechanegocio.FechaNegocioNoDisponibleException;
import com.grupob.banquito.gestioncartera.operacion.OperacionNoEncontradaException;
import com.grupob.banquito.gestioncartera.operacion.OperacionNoPermitidaException;
import com.grupob.banquito.gestioncartera.parametro.ParametroNoDisponibleException;
import java.util.stream.Collectors;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Order(Ordered.HIGHEST_PRECEDENCE)
@RestControllerAdvice(basePackages = "com.grupob.banquito.gestioncartera.desembolso")
public class ManejadorExcepcionDesembolso {

    @ExceptionHandler(OperacionNoEncontradaException.class)
    public ProblemDetail manejarNoEncontrada(OperacionNoEncontradaException excepcion) {
        return problema(HttpStatus.NOT_FOUND, "Operación no encontrada", excepcion.getMessage());
    }

    @ExceptionHandler({SolicitudNoDisponibleException.class, OperacionNoPermitidaException.class})
    public ProblemDetail manejarNoPermitido(RuntimeException excepcion) {
        return problema(HttpStatus.CONFLICT, "No se puede desembolsar", excepcion.getMessage());
    }

    @ExceptionHandler({ParametroNoDisponibleException.class, FechaNegocioNoDisponibleException.class,
            IntegracionNoDisponibleException.class, ContabilidadNoDisponibleException.class})
    public ProblemDetail manejarServicioNoDisponible(RuntimeException excepcion) {
        return problema(HttpStatus.SERVICE_UNAVAILABLE, "Servicio no disponible", excepcion.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail manejarDatosInvalidos(MethodArgumentNotValidException excepcion) {
        String detalle = excepcion.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .collect(Collectors.joining("; "));
        return problema(HttpStatus.BAD_REQUEST, "Datos no válidos", detalle);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ProblemDetail manejarCuerpoIlegible(HttpMessageNotReadableException excepcion) {
        return problema(HttpStatus.BAD_REQUEST, "Datos no válidos", "El cuerpo de la petición no tiene el formato esperado.");
    }

    @ExceptionHandler(MissingRequestHeaderException.class)
    public ProblemDetail manejarCabeceraFaltante(MissingRequestHeaderException excepcion) {
        return problema(HttpStatus.BAD_REQUEST, "Datos no válidos", "Falta la cabecera " + excepcion.getHeaderName() + ".");
    }

    private ProblemDetail problema(HttpStatus estado, String titulo, String detalle) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(estado, detalle);
        problema.setTitle(titulo);
        return problema;
    }
}
