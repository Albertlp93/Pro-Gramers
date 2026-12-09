package com.biblioteca.api.controller;

import com.biblioteca.api.dto.AutorResponse;
import com.biblioteca.repository.AutorRepository;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/autores")
public class AutorPublicApiController {

    private final AutorRepository autorRepository;

    public AutorPublicApiController(AutorRepository autorRepository) {
        this.autorRepository = autorRepository;
    }

    @GetMapping
    public List<AutorResponse> listar() {
        return autorRepository.findAll()
                .stream()
                .map(AutorResponse::desde)
                .toList();
    }
}