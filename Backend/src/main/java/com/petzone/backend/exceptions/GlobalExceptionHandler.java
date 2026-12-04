package com.petzone.backend.exceptions;

import java.util.Map;
import java.util.LinkedHashMap;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.dao.DataIntegrityViolationException;

import org.springframework.security.access.AccessDeniedException;

import org.springframework.web.server.ResponseStatusException;

import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(CorreoRegistradoException.class)
    public ResponseEntity<Map<String, String>> manejarCorreoRegistrado(
            CorreoRegistradoException exception
    ) {

        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(Map.of(
                    "mensaje",
                    exception.getMessage()
                ));

    }

    @ExceptionHandler(RecursoNoEncontradoException.class)
    public ResponseEntity<Map<String, String>> manejarRecursoNoEncontrado(
            RecursoNoEncontradoException exception
    ) {

        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(Map.of(
                    "mensaje",
                    exception.getMessage()
                ));

    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> manejarValidacion(
            MethodArgumentNotValidException exception
    ) {

        Map<String, String> errores =
                new LinkedHashMap<>();

        exception.getBindingResult()
                .getFieldErrors()
                .forEach(error ->
                    errores.putIfAbsent(
                        error.getField(),
                        error.getDefaultMessage() != null
                            ? error.getDefaultMessage()
                            : "Valor no valido"
                    )
                );

        exception.getBindingResult()
                .getGlobalErrors()
                .forEach(error ->
                    errores.putIfAbsent(
                        error.getObjectName(),
                        error.getDefaultMessage() != null
                            ? error.getDefaultMessage()
                            : "Datos no validos"
                    )
                );

        Map<String, Object> respuesta =
                new LinkedHashMap<>();

        respuesta.put(
            "mensaje",
            "Revisa los datos ingresados"
        );

        respuesta.put("errores", errores);

        return ResponseEntity
                .badRequest()
                .body(respuesta);

    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, String>> manejarIntegridad(
            DataIntegrityViolationException exception
    ) {

        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(Map.of(
                    "mensaje",
                    "No fue posible guardar los datos. "
                    + "Verifica que la informacion no este duplicada."
                ));

    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<Map<String, String>> manejarAccesoDenegado(
            AccessDeniedException exception
    ) {

        return ResponseEntity
                .status(HttpStatus.FORBIDDEN)
                .body(Map.of(
                    "mensaje",
                    "No tienes permisos para realizar esta operacion"
                ));

    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, String>> manejarEstadoHttp(
            ResponseStatusException exception
    ) {

        String mensaje = "No fue posible realizar la operacion";

        if (
            exception.getStatusCode().is4xxClientError() &&
            exception.getReason() != null
        ) {

            mensaje = exception.getReason();

        }

        return ResponseEntity
                .status(exception.getStatusCode())
                .body(Map.of(
                    "mensaje",
                    mensaje
                ));

    }

}