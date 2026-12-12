package com.biblioteca.service;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

import com.biblioteca.api.dto.TokenResponse;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

@Service
public class TokenService {

    private final JwtEncoder jwtEncoder;
    private final Duration duracion;

    public TokenService(
            JwtEncoder jwtEncoder,
            @Value("${api.jwt.duracion}") Duration duracion) {

        this.jwtEncoder = jwtEncoder;
        this.duracion = duracion;
    }

    // Crea el token con la firma de mail y roles del usuario
    public TokenResponse generar(Authentication autenticacion) {
        Instant ahora = Instant.now();

        List<String> roles = autenticacion.getAuthorities().stream()
            .map(GrantedAuthority::getAuthority)
            .filter(nombre -> nombre.startsWith("ROLE_"))
            .toList();

        JwtClaimsSet datos = JwtClaimsSet.builder()
            .subject(autenticacion.getName())
            .issuedAt(ahora)
            .expiresAt(ahora.plus(duracion))
            .claim("roles", roles)
            .build();

        JwsHeader cabecera = JwsHeader.with(MacAlgorithm.HS256).build();

        String token = jwtEncoder
            .encode(JwtEncoderParameters.from(cabecera, datos))
            .getTokenValue();

        return new TokenResponse(token, "Bearer", duracion.toSeconds());
    }
}