package com.biblioteca.api.dto;

import com.biblioteca.model.Libro;
import com.biblioteca.model.Prestamo;

import java.time.LocalDate;

// Préstamo tal como lo devuelve la API, con un resumen del libro.
// No incluye el usuario: en /api/prestamos/mios siempre es el del token.
public record PrestamoResponse(
        Long id,
        LocalDate fechaPrestamo,
        LocalDate fechaDevolucionPrevista,
        LocalDate fechaDevolucion,
        String estado,
        String estadoVisual,
        LibroResumen libro) {

    public record LibroResumen(Long id, String isbn, String titulo) {

        static LibroResumen desde(Libro libro) {
            return new LibroResumen(
                libro.getId(), libro.getIsbn(), libro.getTitulo());
        }
    }

    public static PrestamoResponse desde(Prestamo prestamo) {
        return new PrestamoResponse(
            prestamo.getId(),
            prestamo.getFechaPrestamo(),
            prestamo.getFechaDevolucionPrevista(),
            prestamo.getFechaDevolucion(),
            prestamo.getEstado(),
            prestamo.getEstadoVisual(),
            LibroResumen.desde(prestamo.getLibro())
        );
    }
}
