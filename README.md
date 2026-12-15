# Pro-Gramers
FP.449 - (P) Aplicación back-end con tecn. Java en serv. de apps

Aplicación de gestión de una biblioteca desarrollada en equipo. En el producto 2 se añade la base de datos MySQL, los modelos con Spring Data JPA, el CRUD completo de libros, los listados de autores, usuarios y préstamos, y la ejecución completa con Docker Compose.


## Tecnologías utilizadas:
- Java 21.
- Spring Boot 4.1.1.
- Gradle, mediante Gradle Wrapper incluido en el repositorio.
- Spring Web MVC, Thymeleaf y Bean Validation.
- Spring Data JPA (Hibernate) y MySQL 8.4.
- Docker y Docker Compose.
- VS Code con extensiones de Java, Spring Boot y Gradle.

Spring Boot utiliza Tomcat integrado como servidor web.


## Requisitos del proyecto:
- Docker Desktop con el motor iniciado. Es lo único necesario para ejecutar con Docker.
- Git.
- Para ejecutar con Gradle: JDK 21 instalado y `JAVA_HOME` y `PATH` configurados para Java 21.


## Descargar el proyecto:
Ejecutar el siguiente comando:
- git clone https://github.com/Albertlp93/Pro-Gramers.git


## Configurar las contraseñas (una sola vez):
Las contraseñas de MySQL no se guardan en el repositorio. Se crea un archivo `.env` a partir de la plantilla y se editan sus valores:
- copy .env.example .env
- notepad .env

El archivo `.env` está en `.gitignore` y no se sube a GitHub.


## Ejecutar con Docker Compose (recomendado):
Antes de empezar, iniciar Docker Desktop y comprobar que los puertos 8081 y 3307 están libres.

### 1. Construir y arrancar:
- docker compose up -d --build

El Dockerfile es multietapa: la primera etapa compila el proyecto con Gradle dentro del contenedor y la segunda ejecuta el JAR con Java 21 JRE. No hace falta compilar antes en el equipo.

Compose arranca dos servicios:
- `mysql`: MySQL 8.4. La primera vez crea las tablas con `database/schema.sql` y carga los datos de ejemplo con `database/data.sql`.
- `app`: la aplicación. Espera a que MySQL esté listo (healthcheck) antes de arrancar.

### 2. Comprobar que funciona:
- docker compose ps

Cuando `mysql` aparezca como `healthy` y `app` como `running`, acceder a:
`http://localhost:8081`

Para consultar los mensajes de la aplicación:
- docker compose logs app

### 3. Detener y volver a iniciar:
- docker compose stop
- docker compose start

### 4. Actualizar después de cambiar el código:
- docker compose up -d --build

### 5. Borrar los contenedores:
- docker compose down: elimina los contenedores y conserva los datos.
- docker compose down -v: elimina también el volumen `mysql_data`. La próxima vez se vuelven a crear las tablas y los datos de ejemplo.

Los scripts de `database/` solo se ejecutan cuando el volumen está vacío. Si se modifica `schema.sql` o `data.sql`, hay que usar `docker compose down -v` para aplicarlos.

### 6. Actualizar desde el producto 2 (producto 3):
El producto 3 añade a la base de datos la tabla `roles`, los campos `password`, `activo` y `rol_id` en `usuarios` y la tabla `usuario_libro_favorito`. Si ya se había arrancado el producto 2, hay dos opciones:
- Recrear la base de datos (se pierden los datos): `docker compose down -v` y después `docker compose up -d --build`.
- Conservar los datos: ejecutar una vez `database/migracion_producto3.sql` sobre la base de datos existente.

Usuarios de demostración (contraseñas cifradas con BCrypt en `data.sql`):
- Administrador: `admin@biblioteca.com` / `Admin2026Biblio`
- Usuarios: cualquiera de los usuarios de ejemplo (por ejemplo `laura.martinez@example.com`) / `Usuario2026Biblio`


## Ejecutar con Gradle (desarrollo):
La aplicación usa el MySQL de Docker Compose, publicado en `localhost:3307`.

### 1. Arrancar solo MySQL:
- docker compose up -d mysql

### 2. Indicar la contraseña y arrancar la aplicación (PowerShell):
- $env:DB_PASSWORD="la_misma_clave_que_BIBLIOTECA_DB_PASSWORD"
- $env:JWT_SECRET="la_misma_clave_que_BIBLIOTECA_JWT_SECRET"
- .\gradlew.bat bootRun --console=plain

Luego, acceder a `http://localhost:8081`. Para detener la aplicación, pulsar `Ctrl + C`.

Los tests (`.\gradlew.bat test`) también necesitan MySQL arrancado y las variables `DB_PASSWORD` y `JWT_SECRET`.


## Funcionalidades:
| Ruta | Descripción |
| --- | --- |
| `/` | Inicio con el número de libros, autores, usuarios y préstamos |
| `/libros` | Listado de libros con sus autores, y botones de editar y eliminar |
| `/libros/nuevo` | Alta de un libro con validación y selección de autores |
| `/libros/{id}/editar` | Edición de un libro |
| `/libros/{id}/eliminar` | Borrado tras confirmar en un modal de Bootstrap. No se permite si el libro tiene préstamos |
| `/autores` | Listado de autores |
| `/usuarios` | Listado de usuarios |
| `/prestamos` | Listado de préstamos con su estado (pendiente, retrasado o devuelto) |


## API REST (producto 4):
La API está en `/api/**`, devuelve JSON y tiene su propia seguridad (sin sesión ni CSRF), separada de la web. Los endpoints protegidos necesitan un token JWT en la cabecera `Authorization: Bearer <token>`.

| Método | Ruta | Acceso | Respuesta |
| --- | --- | --- | --- |
| GET | `/api/libros` | Público | 200, libros con sus autores |
| GET | `/api/autores` | Público | 200, autores |
| POST | `/api/auth/login` | Público | 200 con el token (`token`, `tipo`, `expiraEn`); 401 si las credenciales son incorrectas |
| GET | `/api/prestamos/mios` | USER | 200, préstamos del usuario del token |
| POST | `/api/libros` | ADMIN | 201 con el libro creado y cabecera `Location` |
| PUT | `/api/libros/{id}` | ADMIN | 200 con el libro actualizado |

Cuerpo de `POST /api/auth/login`:
```json
{ "email": "admin@biblioteca.com", "password": "Admin2026Biblio" }
```

Cuerpo de `POST /api/libros` y `PUT /api/libros/{id}` (mismas reglas que el formulario web):
```json
{ "isbn": "9788499890944", "titulo": "El nombre del viento", "editorial": "Plaza & Janés",
  "anioPublicacion": 2007, "genero": "Fantasía", "ejemplaresDisponibles": 3, "autorIds": [1, 2] }
```

Todos los errores usan el mismo formato JSON: `{"fecha", "estado", "error", "mensaje", "ruta", "campos"}`.
- 400: datos no válidos, año futuro, autores inexistentes o JSON mal formado (`campos` indica el error de cada campo).
- 401: falta el token, no es válido o ha caducado (dura 1 hora).
- 403: el rol del token no tiene permiso.
- 404: el libro no existe.
- 409: el ISBN ya existe.

Usuarios de prueba (`database/data.sql`): `admin@biblioteca.com` / `Admin2026Biblio` (ADMIN) y `laura.martinez@example.com` / `Usuario2026Biblio` (USER, con un préstamo).

### Swagger UI:
Con la aplicación arrancada, la documentación está en `http://localhost:8081/swagger-ui.html` (especificación OpenAPI en `/v3/api-docs`). No necesita iniciar sesión en la web. Para probar los endpoints protegidos: ejecutar `POST /api/auth/login`, copiar el `token`, pulsar **Authorize** y pegarlo.

### Postman:
La colección está en `postman/Biblioteca-Producto4.postman_collection.json` (Postman > **Import**). También está en formato de workspace local en `postman/Producto 4 - API Biblioteca (FP065)/`.
- 12 peticiones con tests: los 6 endpoints y los errores 401, 403, 409, 400 y 404.
- Los logins guardan solos `tokenAdmin` y `tokenUser`; el alta guarda `libroId` y genera un ISBN nuevo en cada ejecución.
- Se puede ejecutar entera con **Run collection** (en orden) o por terminal: `npx newman run postman/Biblioteca-Producto4.postman_collection.json`.


## Validaciones del formulario de libros:
Se valida en dos capas. El navegador bloquea los valores con formato incorrecto (`required`, `pattern`, `min`, `max`) y el servidor vuelve a validar siempre, aunque se salte el navegador.

| Campo | Regla | Dónde |
| --- | --- | --- |
| Título | Obligatorio, máximo 100 caracteres | `Libro.java` (`@NotBlank`, `@Size`) |
| ISBN | Obligatorio, exactamente 13 dígitos sin guiones ni espacios | `Libro.java` (`@NotBlank`, `@Pattern`) |
| ISBN | No puede repetirse | `LibroController` (`existsByIsbn`, `existsByIsbnAndIdNot`) |
| Año de publicación | Mayor que cero y no posterior al año actual | `Libro.java` (`@Min`) y `LibroController` (`validarAnio`) |
| Editorial / Género | Máximo 100 / 50 caracteres | `Libro.java` (`@Size`) |
| Ejemplares disponibles | Obligatorio, 0 o más | `Libro.java` (`@NotNull`, `@Min`) |
| Autores | Al menos uno | `Libro.java` (`@NotEmpty`) |

Los errores se muestran debajo de cada campo con `th:errors`.


## Mensajes de la aplicación (`messages.properties`):
Los textos de la aplicación están en `src/main/resources/messages.properties`. Spring Boot carga este archivo automáticamente, en UTF-8, sin configuración adicional.

Contiene:
- Mensajes de validación y avisos de libros (creado, actualizado, eliminado, errores al borrar).
- Menú de navegación, botones comunes y ayudas de los formularios.
- Avisos de listados vacíos y estados de préstamo (pendiente, retrasado, devuelto).

Las claves siguen el formato `entidad.campo.regla`, por ejemplo `libro.anio.futuro`. Se usan así:
- En las anotaciones de validación: `@NotBlank(message = "{libro.isbn.obligatorio}")`.
- En el controlador: `resultado.rejectValue("isbn", "libro.isbn.duplicado")` o el método `texto("libro.creado")`, que usa `MessageSource`.
- En las vistas Thymeleaf: `th:text="#{boton.guardar}"`.

Para añadir otro idioma basta con crear `messages_en.properties` con las mismas claves.


## Modelo de datos:
- `usuarios`, `libros`, `autores` y `prestamos`.
- Un usuario realiza muchos préstamos y cada préstamo corresponde a un libro (relaciones 1:N, `@ManyToOne`).
- Un libro tiene uno o varios autores y un autor escribe uno o varios libros (relación N:M, `@ManyToMany` con la tabla intermedia `libro_autor`).


## Estructura principal del proyecto:
- `src/main/java/com/biblioteca/model/`: entidades JPA `Usuario`, `Libro`, `Autor` y `Prestamo`.
- `src/main/java/com/biblioteca/repository/`: repositorios Spring Data JPA.
- `src/main/java/com/biblioteca/controller/`: controladores MVC (inicio, CRUD de libros y listados).
- `src/main/java/com/biblioteca/api/`: API REST: controladores (`controller`), DTO (`dto`) y errores en JSON (`error`).
- `src/main/java/com/biblioteca/config/`: seguridad de la web (`SecurityConfig`), de la API (`ApiSecurityConfig`, `JwtConfig`) y Swagger (`OpenApiConfig`).
- `src/main/java/com/biblioteca/service/`: lógica de negocio (`LibroService`, `TokenService`, favoritos y registro).
- `src/main/resources/templates/`: vistas Thymeleaf y menú común en `fragments/menu.html`.
- `src/main/resources/static/css/estilos.css`: estilos de la aplicación.
- `src/main/resources/application.properties`: puerto 8081 y conexión a MySQL mediante variables de entorno.
- `src/main/resources/messages.properties`: textos y mensajes de validación de la aplicación.
- `database/schema.sql`: creación de las tablas a partir del diagrama E/R.
- `database/data.sql`: datos de ejemplo.
- `database/corregir_acentos.sql`: corrección de acentos para bases de datos cargadas antes de usar `utf8mb4`.
- `build.gradle`: configuración de Java, Spring Boot y dependencias.
- `Dockerfile`: imagen multietapa (compilación y ejecución).
- `.dockerignore`: archivos que no se envían a Docker al construir la imagen.
- `compose.yaml`: servicios `mysql` y `app`.
- `.env.example`: plantilla de las contraseñas y de la clave JWT.
- `postman/`: colección de Postman de la API.


## Trabajo colaborativo:
Cada miembro trabaja en su propia rama. Los cambios se guardan en commits y se publican en GitHub. Para incorporarlos a `main`, se abre una pull request y se revisa en equipo.

La carpeta `build/` y la caché `.gradle/` no deben incluirse en los commits. Los archivos de Gradle Wrapper sí se comparten.


## Estado actual del proyecto:
La aplicación se conecta a MySQL, muestra el inicio con contadores, permite el CRUD completo de libros con validaciones y confirmación de borrado, y lista autores, usuarios y préstamos. Los textos se centralizan en `messages.properties`. Desde el producto 3 tiene login, registro y roles ADMIN/USER, y desde el producto 4 una API REST en `/api` con JWT, documentada con Swagger UI y probada con Postman. Se ejecuta completa con Docker Compose.


## Documentación oficial:
- Spring Boot: https://docs.spring.io/spring-boot/
- Gradle: https://docs.gradle.org/
- Docker: https://docs.docker.com/
- Docker Compose: https://docs.docker.com/compose/
- Spring Data JPA: https://docs.spring.io/spring-data/jpa/reference/
- MySQL: https://dev.mysql.com/doc/
- Git: https://git-scm.com/doc
- Eclipse Temurin: https://adoptium.net/
- Spring Security OAuth2 Resource Server (JWT): https://docs.spring.io/spring-security/reference/servlet/oauth2/resource-server/jwt.html
- springdoc-openapi: https://springdoc.org/
- Postman: https://learning.postman.com/docs/
