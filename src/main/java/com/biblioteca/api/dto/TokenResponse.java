package com.biblioteca.api.dto;

// Respuesta del login de la API. "expiraEn" son los segundos de validez.
public record TokenResponse(String token, String tipo, long expiraEn) {
}