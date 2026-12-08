package com.biblioteca.exception;

// El valor ya existe en otro registro (ISBN repetido). La API responde 409.
public class DatoDuplicadoException extends RuntimeException {

    private final String campo;

    public DatoDuplicadoException(String campo, String mensaje) {
        super(mensaje);
        this.campo = campo;
    }

    public String getCampo() {
        return campo;
    }
}
