package com.biblioteca.api.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;

import java.util.Locale;

import com.biblioteca.api.dto.LoginRequest;
import com.biblioteca.api.dto.TokenResponse;
import com.biblioteca.service.TokenService;

import jakarta.validation.Valid;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "Autenticación", description = "Obtención del token JWT")
@RequestMapping("/api/auth")
public class AuthApiController {

    private final AuthenticationManager authenticationManager;
    private final TokenService tokenService;

    public AuthApiController(
            AuthenticationManager authenticationManager,
            TokenService tokenService) {

        this.authenticationManager = authenticationManager;
        this.tokenService = tokenService;
    }

    // DEvuelve JWT una vez comprobado.
    @Operation(summary = "Login de la API (público)",
        description = "Recibe email y contraseña de un usuario de la biblioteca y devuelve "
            + "un token JWT válido durante 1 hora para la cabecera Authorization: Bearer.")
    @ApiResponse(responseCode = "200", description = "Credenciales correctas: token JWT")
    @ApiResponse(responseCode = "400", description = "Falta el email o la contraseña")
    @ApiResponse(responseCode = "401", description = "Correo o contraseña incorrectos")
    @PostMapping("/login")
    public TokenResponse login(@Valid @RequestBody LoginRequest datos) {
        String email = datos.email().strip().toLowerCase(Locale.ROOT);

        Authentication autenticacion = authenticationManager.authenticate(
            UsernamePasswordAuthenticationToken.unauthenticated(
                email, datos.password()));

        return tokenService.generar(autenticacion);
    }
}