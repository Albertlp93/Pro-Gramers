package com.biblioteca.service;

import com.biblioteca.api.dto.LibroRequest;
import com.biblioteca.exception.DatoDuplicadoException;
import com.biblioteca.exception.DatoInvalidoException;
import com.biblioteca.exception.RecursoNoEncontradoException;
import com.biblioteca.model.Autor;
import com.biblioteca.model.Libro;
import com.biblioteca.repository.AutorRepository;
import com.biblioteca.repository.LibroRepository;

import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Year;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

// Alta y edición de libros desde la API REST, con las mismas reglas
// de negocio que el formulario web: ISBN único, año no futuro y autores existentes.
@Service
public class LibroService {

    private final LibroRepository libroRepository;
    private final AutorRepository autorRepository;
    private final MessageSource messageSource;

    public LibroService(
            LibroRepository libroRepository,
            AutorRepository autorRepository,
            MessageSource messageSource) {

        this.libroRepository = libroRepository;
        this.autorRepository = autorRepository;
        this.messageSource = messageSource;
    }

    @Transactional
    public Libro crear(LibroRequest datos) {
        if (libroRepository.existsByIsbn(datos.isbn())) {
            throw new DatoDuplicadoException("isbn", texto("libro.isbn.duplicado"));
        }

        Libro libro = new Libro();
        copiarDatos(datos, libro);

        return libroRepository.save(libro);
    }

    @Transactional
    public Libro actualizar(Long id, LibroRequest datos) {
        Libro libro = libroRepository.findById(id)
            .orElseThrow(() -> new RecursoNoEncontradoException(
                texto("libro.noEncontrado")));

        if (libroRepository.existsByIsbnAndIdNot(datos.isbn(), id)) {
            throw new DatoDuplicadoException("isbn", texto("libro.isbn.duplicadoOtro"));
        }

        copiarDatos(datos, libro);

        return libroRepository.save(libro);
    }

    private void copiarDatos(LibroRequest datos, Libro libro) {
        validarAnio(datos.anioPublicacion());

        libro.setIsbn(datos.isbn());
        libro.setTitulo(datos.titulo());
        libro.setEditorial(datos.editorial());
        libro.setAnioPublicacion(datos.anioPublicacion());
        libro.setGenero(datos.genero());
        libro.setEjemplaresDisponibles(datos.ejemplaresDisponibles());
        libro.setAutores(buscarAutores(datos.autorIds()));
    }

    private void validarAnio(Integer anio) {
        int anioActual = Year.now().getValue();

        if (anio != null && anio > anioActual) {
            throw new DatoInvalidoException("anioPublicacion",
                texto("libro.anio.futuro", String.valueOf(anioActual)));
        }
    }

    // Devuelve los autores pedidos o falla indicando qué ids no existen.
    private Set<Autor> buscarAutores(Set<Long> ids) {
        List<Autor> encontrados = autorRepository.findAllById(ids);

        if (encontrados.size() != ids.size()) {
            Set<Long> inexistentes = new TreeSet<>(ids);
            encontrados.forEach(autor -> inexistentes.remove(autor.getId()));

            throw new DatoInvalidoException("autorIds",
                texto("libro.autor.noEncontrado", inexistentes.toString()));
        }

        return new HashSet<>(encontrados);
    }

    private String texto(String clave, Object... argumentos) {
        return messageSource.getMessage(
            clave, argumentos, LocaleContextHolder.getLocale());
    }
}
