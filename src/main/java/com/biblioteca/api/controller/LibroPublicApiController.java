package com.biblioteca.api.controller;

import com.biblioteca.api.dto.LibroResponse;
import com.biblioteca.repository.LibroRepository;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/libros")
public class LibroPublicApiController {

    private final LibroRepository libroRepository;

    public LibroPublicApiController(LibroRepository libroRepository) {
        this.libroRepository = libroRepository;
    }

    @GetMapping
    public List<LibroResponse> listar() {
        return libroRepository.findAll()
                .stream()
                .map(LibroResponse::desde)
                .toList();
    }
}