package com.grupob.banquito.gestioncartera.operacion.internal;

import com.grupob.banquito.gestioncartera.operacion.OperacionNoEncontradaException;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@Order(Ordered.HIGHEST_PRECEDENCE)
@RestControllerAdvice(basePackages = "com.grupob.banquito.gestioncartera.operacion")
public class ManejadorExcepcionOperacion {

    @ExceptionHandler(OperacionNoEncontradaException.class)
    public ProblemDetail manejarNoEncontrada(OperacionNoEncontradaException excepcion) {
        return problema(HttpStatus.NOT_FOUND, "Operación no encontrada", excepcion.getMessage());
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ProblemDetail manejarTipoInvalido(MethodArgumentTypeMismatchException excepcion) {
        return problema(HttpStatus.BAD_REQUEST, "Datos no válidos", "El valor de " + excepcion.getName() + " no es válido.");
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
