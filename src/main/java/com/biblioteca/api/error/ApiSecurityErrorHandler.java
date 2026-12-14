package com.biblioteca.api.error;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

import com.biblioteca.api.dto.ErrorResponse;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.context.MessageSource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import tools.jackson.databind.json.JsonMapper;

// Errores de seguridad de /api en JSON, con el mismo formato que el resto.
@Component
public class ApiSecurityErrorHandler
        implements AuthenticationEntryPoint, AccessDeniedHandler {

    private final JsonMapper jsonMapper;
    private final MessageSource messageSource;

    public ApiSecurityErrorHandler(
            JsonMapper jsonMapper, MessageSource messageSource) {

        this.jsonMapper = jsonMapper;
        this.messageSource = messageSource;
    }

    // 401: error token.
    @Override
    public void commence(
            HttpServletRequest peticion, HttpServletResponse respuesta,
            AuthenticationException ex) throws IOException {

        respuesta.setHeader(HttpHeaders.WWW_AUTHENTICATE, "Bearer");
        escribir(HttpStatus.UNAUTHORIZED, "api.error.noAutenticado",
            peticion, respuesta);
    }

    // 403: sin permisos.
    @Override
    public void handle(
            HttpServletRequest peticion, HttpServletResponse respuesta,
            AccessDeniedException ex) throws IOException {

        escribir(HttpStatus.FORBIDDEN, "api.error.sinPermiso",
            peticion, respuesta);
    }

    private void escribir(
            HttpStatus estado, String clave,
            HttpServletRequest peticion, HttpServletResponse respuesta)
            throws IOException {

        ErrorResponse cuerpo = ErrorResponse.de(
            estado.value(), estado.getReasonPhrase(),
            messageSource.getMessage(clave, null, peticion.getLocale()),
            peticion.getRequestURI());

        respuesta.setStatus(estado.value());
        respuesta.setContentType(MediaType.APPLICATION_JSON_VALUE);
        respuesta.setCharacterEncoding(StandardCharsets.UTF_8.name());
        respuesta.getWriter().write(jsonMapper.writeValueAsString(cuerpo));
    }
}