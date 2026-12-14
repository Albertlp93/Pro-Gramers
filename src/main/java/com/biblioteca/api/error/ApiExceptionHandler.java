package com.biblioteca.api.error;

import com.biblioteca.api.dto.ErrorResponse;
import com.biblioteca.exception.DatoDuplicadoException;
import com.biblioteca.exception.DatoInvalidoException;
import com.biblioteca.exception.RecursoNoEncontradoException;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.LinkedHashMap;
import java.util.Map;

// Convierte los errores de los controladores de /api en JSON con formato ErrorResponse.
// Solo afecta al paquete api: la web Thymeleaf sigue con sus páginas de error.
@RestControllerAdvice(basePackages = "com.biblioteca.api")
public class ApiExceptionHandler {

    private final MessageSource messageSource;

    public ApiExceptionHandler(MessageSource messageSource) {
        this.messageSource = messageSource;
    }

    // 400: falla alguna anotación de validación del cuerpo (@NotBlank, @Pattern...).
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> validacion(
            MethodArgumentNotValidException ex, HttpServletRequest peticion) {

        Map<String, String> campos = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(error ->
            campos.putIfAbsent(error.getField(), error.getDefaultMessage()));

        return responder(HttpStatus.BAD_REQUEST,
            texto("api.error.validacion"), peticion, campos);
    }

    // 400: regla de negocio de un campo (año futuro, autor inexistente).
    @ExceptionHandler(DatoInvalidoException.class)
    public ResponseEntity<ErrorResponse> datoInvalido(
            DatoInvalidoException ex, HttpServletRequest peticion) {

        return responder(HttpStatus.BAD_REQUEST, ex.getMessage(), peticion,
            Map.of(ex.getCampo(), ex.getMessage()));
    }

    // 400: el cuerpo no es JSON válido o un campo tiene un tipo incorrecto.
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> jsonInvalido(
            HttpMessageNotReadableException ex, HttpServletRequest peticion) {

        return responder(HttpStatus.BAD_REQUEST,
            texto("api.error.jsonInvalido"), peticion, Map.of());
    }

    // 400: parámetro de la ruta con tipo incorrecto, por ejemplo /api/libros/abc.
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> parametroInvalido(
            MethodArgumentTypeMismatchException ex, HttpServletRequest peticion) {

        return responder(HttpStatus.BAD_REQUEST,
            texto("api.error.parametro", ex.getName()), peticion, Map.of());
    }

    // 401: correo o contraseña incorrectos, o cuenta desactivada.
    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ErrorResponse> credenciales(
            AuthenticationException ex, HttpServletRequest peticion) {

        return responder(HttpStatus.UNAUTHORIZED,
            texto("api.error.credenciales"), peticion, Map.of());
    }

    // 404: el libro (u otro recurso) no existe.
    @ExceptionHandler(RecursoNoEncontradoException.class)
    public ResponseEntity<ErrorResponse> noEncontrado(
            RecursoNoEncontradoException ex, HttpServletRequest peticion) {

        return responder(HttpStatus.NOT_FOUND, ex.getMessage(), peticion, Map.of());
    }

    // 409: valor único repetido (ISBN).
    @ExceptionHandler(DatoDuplicadoException.class)
    public ResponseEntity<ErrorResponse> duplicado(
            DatoDuplicadoException ex, HttpServletRequest peticion) {

        return responder(HttpStatus.CONFLICT, ex.getMessage(), peticion,
            Map.of(ex.getCampo(), ex.getMessage()));
    }

    // 409: restricción de la base de datos no cubierta por las validaciones.
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> integridad(
            DataIntegrityViolationException ex, HttpServletRequest peticion) {

        return responder(HttpStatus.CONFLICT,
            texto("api.error.integridad"), peticion, Map.of());
    }

    private ResponseEntity<ErrorResponse> responder(
            HttpStatus estado, String mensaje, HttpServletRequest peticion,
            Map<String, String> campos) {

        ErrorResponse cuerpo = ErrorResponse.de(
            estado.value(), estado.getReasonPhrase(), mensaje,
            peticion.getRequestURI(), campos);

        return ResponseEntity.status(estado).body(cuerpo);
    }

    private String texto(String clave, Object... argumentos) {
        return messageSource.getMessage(
            clave, argumentos, LocaleContextHolder.getLocale());
    }
}
