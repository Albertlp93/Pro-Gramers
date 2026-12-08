package com.biblioteca.api.controller;

import com.biblioteca.api.dto.LibroRequest;
import com.biblioteca.api.dto.LibroResponse;
import com.biblioteca.model.Libro;
import com.biblioteca.service.LibroService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

// Operaciones de escritura sobre libros. Solo ADMIN (regla en la seguridad de /api).
// Los GET de /api/libros están en otro controlador (parte pública).
@RestController
@RequestMapping("/api/libros")
public class LibroAdminApiController {

    private final LibroService libroService;

    public LibroAdminApiController(LibroService libroService) {
        this.libroService = libroService;
    }

    // Crea un libro. Responde 201 con el libro creado y la cabecera Location.
    @PostMapping
    public ResponseEntity<LibroResponse> crear(
            @Valid @RequestBody LibroRequest datos) {

        Libro libro = libroService.crear(datos);

        URI ubicacion = ServletUriComponentsBuilder.fromCurrentRequest()
            .path("/{id}")
            .buildAndExpand(libro.getId())
            .toUri();

        return ResponseEntity.created(ubicacion).body(LibroResponse.desde(libro));
    }

    // Sustituye todos los datos de un libro existente. Responde 200.
    @PutMapping("/{id}")
    public LibroResponse actualizar(
            @PathVariable Long id,
            @Valid @RequestBody LibroRequest datos) {

        return LibroResponse.desde(libroService.actualizar(id, datos));
    }
}
