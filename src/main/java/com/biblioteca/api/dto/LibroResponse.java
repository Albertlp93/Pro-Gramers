package com.biblioteca.api.dto;

import com.biblioteca.model.Libro;

import java.util.Comparator;
import java.util.List;

// Libro tal como lo devuelve la API. No incluye la relación de favoritos.
// Los autores deben estar cargados (EntityGraph o dentro de una transacción).
public record LibroResponse(
        Long id,
        String isbn,
        String titulo,
        String editorial,
        Integer anioPublicacion,
        String genero,
        Integer ejemplaresDisponibles,
        List<AutorResponse> autores) {

    public static LibroResponse desde(Libro libro) {
        List<AutorResponse> autores = libro.getAutores().stream()
            .map(AutorResponse::desde)
            .sorted(Comparator.comparing(AutorResponse::id))
            .toList();

        return new LibroResponse(
            libro.getId(),
            libro.getIsbn(),
            libro.getTitulo(),
            libro.getEditorial(),
            libro.getAnioPublicacion(),
            libro.getGenero(),
            libro.getEjemplaresDisponibles(),
            autores
        );
    }
}
