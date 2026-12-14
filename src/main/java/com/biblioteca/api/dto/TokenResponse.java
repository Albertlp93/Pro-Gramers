package com.biblioteca.api.dto;

// Respuesta del login de la APII
public record TokenResponse(String token, String tipo, long expiraEn) {
}