package com.biblioteca.api.dto;

import java.time.LocalDateTime;
import java.util.Map;

// Formato común de error de toda la API (400, 401, 403, 404, 409...).
// "campos" solo se rellena en errores de validación: campo -> mensaje.
public record ErrorResponse(
        LocalDateTime fecha,
        int estado,
        String error,
        String mensaje,
        String ruta,
        Map<String, String> campos) {

    public static ErrorResponse de(
            int estado, String error, String mensaje, String ruta) {
        return new ErrorResponse(
            LocalDateTime.now(), estado, error, mensaje, ruta, Map.of());
    }

    public static ErrorResponse de(
            int estado, String error, String mensaje, String ruta,
            Map<String, String> campos) {
        return new ErrorResponse(
            LocalDateTime.now(), estado, error, mensaje, ruta, campos);
    }
}
