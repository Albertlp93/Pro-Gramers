package com.biblioteca.api.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.Set;

// Cuerpo JSON de POST /api/libros y PUT /api/libros/{id}.
// Mismas validaciones y mensajes que el formulario web (messages.properties).
public record LibroRequest(

        @NotBlank(message = "{libro.isbn.obligatorio}")
        @Pattern(regexp = "[0-9]{13}", message = "{libro.isbn.formato}")
        String isbn,

        @NotBlank(message = "{libro.titulo.obligatorio}")
        @Size(max = 100, message = "{libro.titulo.longitud}")
        String titulo,

        @Size(max = 100, message = "{libro.editorial.longitud}")
        String editorial,

        @Min(value = 1, message = "{libro.anio.minimo}")
        Integer anioPublicacion,

        @Size(max = 50, message = "{libro.genero.longitud}")
        String genero,

        @NotNull(message = "{libro.ejemplares.obligatorio}")
        @Min(value = 0, message = "{libro.ejemplares.minimo}")
        Integer ejemplaresDisponibles,

        @NotEmpty(message = "{libro.autores.obligatorio}")
        Set<Long> autorIds) {
}
