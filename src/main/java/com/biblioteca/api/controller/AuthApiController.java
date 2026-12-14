package com.biblioteca.api.controller;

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
    @PostMapping("/login")
    public TokenResponse login(@Valid @RequestBody LoginRequest datos) {
        String email = datos.email().strip().toLowerCase(Locale.ROOT);

        Authentication autenticacion = authenticationManager.authenticate(
            UsernamePasswordAuthenticationToken.unauthenticated(
                email, datos.password()));

        return tokenService.generar(autenticacion);
    }
}