package com.biblioteca.exception;

// Regla de negocio incumplida en un campo concreto (año futuro, autor inexistente...).
// La API responde 400.
public class DatoInvalidoException extends RuntimeException {

    private final String campo;

    public DatoInvalidoException(String campo, String mensaje) {
        super(mensaje);
        this.campo = campo;
    }

    public String getCampo() {
        return campo;
    }
}
