package com.petzone.backend.exceptions;

public class CorreoRegistradoException
        extends RuntimeException {

    public CorreoRegistradoException(String mensaje) {
        super(mensaje);
    }
}