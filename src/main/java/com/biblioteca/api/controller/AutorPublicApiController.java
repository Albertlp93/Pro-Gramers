package com.biblioteca.api.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;

import com.biblioteca.api.dto.AutorResponse;
import com.biblioteca.repository.AutorRepository;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@Tag(name = "Autores", description = "Autores registrados")
@RequestMapping("/api/autores")
public class AutorPublicApiController {

    private final AutorRepository autorRepository;

    public AutorPublicApiController(AutorRepository autorRepository) {
        this.autorRepository = autorRepository;
    }

    @Operation(summary = "Listar autores (público)",
        description = "Devuelve todos los autores. No necesita token.")
    @ApiResponse(responseCode = "200", description = "Listado de autores en JSON")
    @GetMapping
    public List<AutorResponse> listar() {
        return autorRepository.findAll()
                .stream()
                .map(AutorResponse::desde)
                .toList();
    }
}