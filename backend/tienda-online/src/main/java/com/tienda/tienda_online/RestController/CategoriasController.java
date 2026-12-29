package com.tienda.tienda_online.RestController; // Declara el paquete al que pertenece este controlador REST.

import com.tienda.tienda_online.Dtos.CategoriasDTO; // Importa el DTO que transporta los datos de categoría entre cliente y backend.
import com.tienda.tienda_online.Service.CategoriasService; // Importa el servicio de lógica de negocio de categorías.
import jakarta.validation.Valid; // Importa @Valid para validar los DTOs de entrada según las restricciones definidas.
import org.springframework.http.ResponseEntity; // Importa ResponseEntity para construir respuestas HTTP con código de estado y cuerpo.
import org.springframework.web.bind.annotation.*; // Importa todas las anotaciones de Spring MVC para endpoints REST.
import java.util.List; // Importa List para trabajar con colecciones de elementos en las respuestas.

@RestController // @RestController indica que esta clase expone endpoints REST y serializa los objetos devueltos a JSON automáticamente.
@RequestMapping("/api/categorias") // @RequestMapping define la ruta base de este controlador: todas las rutas comenzarán con /api/categorias.
public class CategoriasController {

    private final CategoriasService categoriasService; // Atributo final que almacena la referencia al servicio de categorías.

    // Constructor que recibe el servicio; Spring lo inyecta automáticamente al crear el controlador.
    public CategoriasController(CategoriasService categoriasService) {
        this.categoriasService = categoriasService; // Asigna el servicio inyectado al atributo de la clase para usarlo en los endpoints.
    }

    // @GetMapping expone GET /api/categorias para listar todas las categorías registradas.
    @GetMapping
    public ResponseEntity<List<CategoriasDTO>> listarTodos() { // Endpoint que devuelve la lista completa de categorías.
        List<CategoriasDTO> categorias = categoriasService.listarTodos(); // Llama al servicio para obtener todas las categorías convertidas a DTO.
        return ResponseEntity.ok(categorias); // Devuelve HTTP 200 OK con la lista de categorías en el cuerpo de la respuesta.
    }

    // @GetMapping("/activas") expone GET /api/categorias/activas para listar solo las categorías activas ordenadas alfabéticamente.
    @GetMapping("/activas")
    public ResponseEntity<List<CategoriasDTO>> listarActivas() { // Endpoint que devuelve solo las categorías activas para mostrarlas en el catálogo.
        List<CategoriasDTO> categoriasActivas = categoriasService.listarActivas(); // Llama al servicio para obtener las categorías activas ordenadas por nombre.
        return ResponseEntity.ok(categoriasActivas); // Devuelve HTTP 200 OK con la lista de categorías activas en el cuerpo.
    }

    // @GetMapping("/{id}") expone GET /api/categorias/{id} para buscar una categoría por su ID.
    @GetMapping("/{id}")
    public ResponseEntity<CategoriasDTO> buscarPorId(@PathVariable String id) { // Endpoint que busca una categoría por su ID recibido en la URL.
        // @PathVariable String id vincula el valor de {id} en la URL al parámetro id del método (String porque el ID de categoría es String).
        CategoriasDTO categoria = categoriasService.buscarPorId(id); // Llama al servicio para buscar la categoría por ID.
        return ResponseEntity.ok(categoria); // Devuelve HTTP 200 OK con la categoría encontrada en el cuerpo.
    }

    // @GetMapping("/slug/{slug}") expone GET /api/categorias/slug/{slug} para buscar una categoría por su slug (URL amigable).
    @GetMapping("/slug/{slug}")
    public ResponseEntity<CategoriasDTO> buscarPorSlug(@PathVariable String slug) { // Endpoint que busca una categoría por su slug recibido en la URL.
        // @PathVariable String slug vincula el valor de {slug} en la URL al parámetro slug del método.
        CategoriasDTO categoria = categoriasService.buscarPorSlug(slug); // Llama al servicio para buscar la categoría por slug.
        return ResponseEntity.ok(categoria); // Devuelve HTTP 200 OK con la categoría encontrada en el cuerpo.
    }

    // @PostMapping expone POST /api/categorias para crear una nueva categoría.
    @PostMapping
    public ResponseEntity<CategoriasDTO> crear(@Valid @RequestBody CategoriasDTO dto) { // Endpoint que crea una categoría a partir del JSON recibido en el cuerpo de la solicitud.
        // @Valid valida el DTO de entrada (@NotBlank, @Size, etc.) antes de ejecutar el método.
        // @RequestBody CategoriasDTO dto deserializa el JSON del cuerpo de la petición en un objeto CategoriasDTO.
        CategoriasDTO categoriaCreada = categoriasService.crear(dto); // Llama al servicio para crear la categoría aplicando las validaciones de negocio.
        return ResponseEntity.status(org.springframework.http.HttpStatus.CREATED).body(categoriaCreada); // Devuelve HTTP 201 Created con la categoría creada en el cuerpo.
    }

    // @PutMapping("/{id}") expone PUT /api/categorias/{id} para actualizar una categoría existente.
    @PutMapping("/{id}")
    public ResponseEntity<CategoriasDTO> actualizar(@PathVariable String id, @Valid @RequestBody CategoriasDTO dto) { // Endpoint que actualiza una categoría por su ID con los datos recibidos en el cuerpo.
        // @PathVariable String id vincula el valor de {id} en la URL al parámetro id del método (String porque el ID de categoría es String).
        // @Valid valida el DTO de entrada antes de procesar la actualización.
        // @RequestBody CategoriasDTO dto deserializa el JSON del cuerpo de la petición en un objeto CategoriasDTO con los nuevos datos.
        CategoriasDTO categoriaActualizada = categoriasService.actualizar(id, dto); // Llama al servicio para actualizar la categoría aplicando las validaciones de negocio.
        return ResponseEntity.ok(categoriaActualizada); // Devuelve HTTP 200 OK con la categoría actualizada en el cuerpo.
    }

    // @DeleteMapping("/{id}") expone DELETE /api/categorias/{id} para eliminar una categoría por su ID.
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable String id) { // Endpoint que elimina una categoría de la base de datos por su ID.
        // @PathVariable String id vincula el valor de {id} en la URL al parámetro id del método (String porque el ID de categoría es String).
        categoriasService.eliminar(id); // Llama al servicio para eliminar la categoría físicamente de la base de datos.
        return ResponseEntity.noContent().build(); // Devuelve HTTP 204 No Content indicando que la operación se realizó correctamente pero no hay cuerpo de respuesta.
    }
}
