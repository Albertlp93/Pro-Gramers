package com.biblioteca.api.controller;

import com.biblioteca.config.OpenApiConfig;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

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
@Tag(name = "Libros", description = "Catálogo de libros")
@RequestMapping("/api/libros")
public class LibroAdminApiController {

    private final LibroService libroService;

    public LibroAdminApiController(LibroService libroService) {
        this.libroService = libroService;
    }

    // Crea un libro. Responde 201 con el libro creado y la cabecera Location.
    @Operation(summary = "Crear un libro (ADMIN)",
        description = "Crea un libro con las mismas reglas que el formulario web: ISBN de 13 "
            + "dígitos y único, año no futuro y al menos un autor existente.",
        security = @SecurityRequirement(name = OpenApiConfig.SECURITY_SCHEME_NAME))
    @ApiResponse(responseCode = "201", description = "Libro creado; cabecera Location con su URL")
    @ApiResponse(responseCode = "400", description = "Datos no válidos o autores inexistentes")
    @ApiResponse(responseCode = "401", description = "Falta el token o no es válido")
    @ApiResponse(responseCode = "403", description = "El token no es de un ADMIN")
    @ApiResponse(responseCode = "409", description = "Ya existe un libro con ese ISBN")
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
    @Operation(summary = "Editar un libro (ADMIN)",
        description = "Sustituye todos los datos del libro indicado.",
        security = @SecurityRequirement(name = OpenApiConfig.SECURITY_SCHEME_NAME))
    @ApiResponse(responseCode = "200", description = "Libro actualizado")
    @ApiResponse(responseCode = "400", description = "Datos no válidos o autores inexistentes")
    @ApiResponse(responseCode = "401", description = "Falta el token o no es válido")
    @ApiResponse(responseCode = "403", description = "El token no es de un ADMIN")
    @ApiResponse(responseCode = "404", description = "El libro no existe")
    @ApiResponse(responseCode = "409", description = "El ISBN pertenece a otro libro")
    @PutMapping("/{id}")
    public LibroResponse actualizar(
            @PathVariable Long id,
            @Valid @RequestBody LibroRequest datos) {

        return LibroResponse.desde(libroService.actualizar(id, datos));
    }
}
