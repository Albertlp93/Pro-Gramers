package com.biblioteca.api.controller;

import com.biblioteca.api.dto.PrestamoResponse;
import com.biblioteca.repository.PrestamoRepository;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/prestamos")
public class PrestamoApiController {

    private final PrestamoRepository prestamoRepository;

    public PrestamoApiController(PrestamoRepository prestamoRepository) {
        this.prestamoRepository = prestamoRepository;
    }

    // Préstamos del usuario autenticado, del más reciente al más antiguo.
    // El nombre de la autenticación es el email (subject del token JWT).
    @GetMapping("/mios")
    public List<PrestamoResponse> misPrestamos(Authentication autenticacion) {
        return prestamoRepository
            .findByUsuarioEmailOrderByFechaPrestamoDesc(autenticacion.getName())
            .stream()
            .map(PrestamoResponse::desde)
            .toList();
    }
}
