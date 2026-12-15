package com.biblioteca.api.controller;

import com.biblioteca.config.OpenApiConfig;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

import com.biblioteca.api.dto.PrestamoResponse;
import com.biblioteca.repository.PrestamoRepository;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@Tag(name = "Préstamos", description = "Préstamos de la cuenta autenticada")
@RequestMapping("/api/prestamos")
public class PrestamoApiController {

    private final PrestamoRepository prestamoRepository;

    public PrestamoApiController(PrestamoRepository prestamoRepository) {
        this.prestamoRepository = prestamoRepository;
    }

    // Préstamos del usuario autenticado, del más reciente al más antiguo.
    // El nombre de la autenticación es el email (subject del token JWT).
    @Operation(summary = "Mis préstamos (USER)",
        description = "Préstamos del usuario del token, del más reciente al más antiguo.",
        security = @SecurityRequirement(name = OpenApiConfig.SECURITY_SCHEME_NAME))
    @ApiResponse(responseCode = "200", description = "Listado de préstamos en JSON")
    @ApiResponse(responseCode = "401", description = "Falta el token o no es válido")
    @ApiResponse(responseCode = "403", description = "El token no es de un USER")
    @GetMapping("/mios")
    public List<PrestamoResponse> misPrestamos(Authentication autenticacion) {
        return prestamoRepository
            .findByUsuarioEmailOrderByFechaPrestamoDesc(autenticacion.getName())
            .stream()
            .map(PrestamoResponse::desde)
            .toList();
    }
}
