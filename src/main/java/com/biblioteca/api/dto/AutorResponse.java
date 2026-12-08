package com.biblioteca.api.dto;

import com.biblioteca.model.Autor;

// Autor tal como lo devuelve la API. Compartido por /api/autores y /api/libros.
public record AutorResponse(
        Long id,
        String nombre,
        String apellidos,
        String nacionalidad) {

    public static AutorResponse desde(Autor autor) {
        return new AutorResponse(
            autor.getId(),
            autor.getNombre(),
            autor.getApellidos(),
            autor.getNacionalidad()
        );
    }
}
