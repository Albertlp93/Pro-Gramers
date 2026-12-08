package com.biblioteca.exception;

// Se lanza cuando el recurso pedido (libro, autor...) no existe. La API responde 404.
public class RecursoNoEncontradoException extends RuntimeException {

    public RecursoNoEncontradoException(String mensaje) {
        super(mensaje);
    }
}
