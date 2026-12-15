package com.biblioteca.api.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;

import com.biblioteca.api.dto.LibroResponse;
import com.biblioteca.repository.LibroRepository;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@Tag(name = "Libros", description = "Catálogo de libros")
@RequestMapping("/api/libros")
public class LibroPublicApiController {

    private final LibroRepository libroRepository;

    public LibroPublicApiController(LibroRepository libroRepository) {
        this.libroRepository = libroRepository;
    }

    @Operation(summary = "Listar libros (público)",
        description = "Devuelve todos los libros con sus autores. No necesita token.")
    @ApiResponse(responseCode = "200", description = "Listado de libros en JSON")
    @GetMapping
    public List<LibroResponse> listar() {
        return libroRepository.findAll()
                .stream()
                .map(LibroResponse::desde)
                .toList();
    }
}