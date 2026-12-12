package com.biblioteca.config;

import com.biblioteca.api.error.ApiSecurityErrorHandler;
import com.biblioteca.model.Rol;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;

// Seguridad de la API.
@Configuration
public class ApiSecurityConfig {

   
    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtGrantedAuthoritiesConverter roles = new JwtGrantedAuthoritiesConverter();
        roles.setAuthoritiesClaimName("roles");
        roles.setAuthorityPrefix("");

        JwtAuthenticationConverter conversor = new JwtAuthenticationConverter();
        conversor.setJwtGrantedAuthoritiesConverter(roles);
        return conversor;
    }

    @Bean
    @Order(1)
    public SecurityFilterChain apiSecurityFilterChain(
            HttpSecurity http,
            JwtAuthenticationConverter jwtAuthenticationConverter,
            ApiSecurityErrorHandler errores) throws Exception {
        http
            .securityMatcher("/api/**")
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(HttpMethod.POST, "/api/auth/login").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/libros", "/api/autores").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/libros").hasAuthority(Rol.ADMIN)
                .requestMatchers(HttpMethod.PUT, "/api/libros/*").hasAuthority(Rol.ADMIN)
                .requestMatchers(HttpMethod.GET, "/api/prestamos/mios").hasAuthority(Rol.USER)
                .anyRequest().authenticated()
            )
            .csrf(csrf -> csrf.disable())
            .sessionManagement(sesion -> sesion
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .oauth2ResourceServer(servidor -> servidor
                .jwt(jwt -> jwt
                    .jwtAuthenticationConverter(jwtAuthenticationConverter))
                .authenticationEntryPoint(errores)
                .accessDeniedHandler(errores))
            .exceptionHandling(ex -> ex
                .authenticationEntryPoint(errores)
                .accessDeniedHandler(errores));

        return http.build();
    }
}