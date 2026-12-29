package com.tienda.tienda_online.RestController; // Declara el paquete al que pertenece este controlador REST.

import com.tienda.tienda_online.Dtos.ResenasDTO; // Importa el DTO que transporta los datos de reseña de producto.
import com.tienda.tienda_online.Service.ResenasService; // Importa el servicio de lógica de negocio de reseñas.
import jakarta.validation.Valid; // Importa @Valid para validar los DTOs de entrada según las restricciones definidas.
import org.springframework.http.ResponseEntity; // Importa ResponseEntity para construir respuestas HTTP con código de estado y cuerpo.
import org.springframework.web.bind.annotation.*; // Importa todas las anotaciones de Spring MVC para endpoints REST.
import java.util.List; // Importa List para trabajar con colecciones de elementos en las respuestas.

@RestController // @RestController indica que esta clase expone endpoints REST y serializa los objetos devueltos a JSON automáticamente.
@RequestMapping("/api/resenas") // @RequestMapping define la ruta base de este controlador: todas las rutas comenzarán con /api/resenas.
public class ResenasController {

    private final ResenasService resenasService; // Atributo final que almacena la referencia al servicio de reseñas.

    // Constructor que recibe el servicio; Spring lo inyecta automáticamente al crear el controlador.
    public ResenasController(ResenasService resenasService) {
        this.resenasService = resenasService; // Asigna el servicio inyectado al atributo de la clase para usarlo en los endpoints.
    }

    // @GetMapping expone GET /api/resenas para listar todas las reseñas registradas.
    @GetMapping
    public ResponseEntity<List<ResenasDTO>> listarTodos() { // Endpoint que devuelve la lista completa de reseñas.
        List<ResenasDTO> resenas = resenasService.listarTodos(); // Llama al servicio para obtener todas las reseñas convertidas a DTO.
        return ResponseEntity.ok(resenas); // Devuelve HTTP 200 OK con la lista de reseñas en el cuerpo de la respuesta.
    }

    // @GetMapping("/{id}") expone GET /api/resenas/{id} para buscar una reseña por su ID.
    @GetMapping("/{id}")
    public ResponseEntity<ResenasDTO> buscarPorId(@PathVariable Long id) { // Endpoint que busca una reseña por su ID recibido en la URL.
        // @PathVariable Long id vincula el valor de {id} en la URL al parámetro id del método.
        ResenasDTO resena = resenasService.buscarPorId(id); // Llama al servicio para buscar la reseña por ID.
        return ResponseEntity.ok(resena); // Devuelve HTTP 200 OK con la reseña encontrada en el cuerpo.
    }

    // @GetMapping("/producto/{productoId}") expone GET /api/resenas/producto/{productoId} para listar las reseñas de un producto.
    @GetMapping("/producto/{productoId}")
    public ResponseEntity<List<ResenasDTO>> listarPorProducto(@PathVariable String productoId) { // Endpoint que lista las reseñas de un producto de la más reciente a la más antigua.
        // @PathVariable String productoId vincula el valor de {productoId} en la URL al parámetro productoId del método.
        List<ResenasDTO> resenas = resenasService.listarPorProducto(productoId); // Llama al servicio para obtener las reseñas del producto ordenadas por fecha de creación descendente.
        return ResponseEntity.ok(resenas); // Devuelve HTTP 200 OK con la lista de reseñas del producto en el cuerpo.
    }

    // @GetMapping("/verificadas/{productoId}") expone GET /api/resenas/verificadas/{productoId} para listar reseñas verificadas de un producto.
    @GetMapping("/verificadas/{productoId}")
    public ResponseEntity<List<ResenasDTO>> listarVerificadasPorProducto(@PathVariable String productoId) { // Endpoint que lista solo las reseñas verificadas de un producto, de la más reciente a la más antigua.
        // @PathVariable String productoId vincula el valor de {productoId} en la URL al parámetro productoId del método.
        List<ResenasDTO> resenasVerificadas = resenasService.listarVerificadasPorProducto(productoId); // Llama al servicio para obtener las reseñas verificadas del producto ordenadas por fecha descendente.
        return ResponseEntity.ok(resenasVerificadas); // Devuelve HTTP 200 OK con la lista de reseñas verificadas en el cuerpo.
    }

    // @GetMapping("/contar/{productoId}") expone GET /api/resenas/contar/{productoId} para contar el total de reseñas de un producto.
    @GetMapping("/contar/{productoId}")
    public ResponseEntity<Long> contarPorProducto(@PathVariable String productoId) { // Endpoint que cuenta el total de reseñas de un producto para actualizar el contador total_resenas.
        // @PathVariable String productoId vincula el valor de {productoId} en la URL al parámetro productoId del método.
        Long total = resenasService.contarPorProducto(Long.valueOf(productoId)); // Llama al servicio para contar las reseñas del producto (convierte el ID de String a Long).
        return ResponseEntity.ok(total); // Devuelve HTTP 200 OK con el número total de reseñas en el cuerpo.
    }

    // @PostMapping expone POST /api/resenas para crear una nueva reseña.
    @PostMapping
    public ResponseEntity<ResenasDTO> crear(@Valid @RequestBody ResenasDTO dto) { // Endpoint que crea una reseña a partir del JSON recibido en el cuerpo de la solicitud.
        // @Valid valida el DTO de entrada (@NotBlank, @NotNull, @Min, @Max, etc.) antes de ejecutar el método.
        // @RequestBody ResenasDTO dto deserializa el JSON del cuerpo de la petición en un objeto ResenasDTO.
        ResenasDTO resenaCreada = resenasService.crear(dto); // Llama al servicio para crear la reseña aplicando las validaciones de negocio.
        return ResponseEntity.status(org.springframework.http.HttpStatus.CREATED).body(resenaCreada); // Devuelve HTTP 201 Created con la reseña creada en el cuerpo.
    }

    // @PutMapping("/{id}") expone PUT /api/resenas/{id} para actualizar una reseña existente.
    @PutMapping("/{id}")
    public ResponseEntity<ResenasDTO> actualizar(@PathVariable Long id, @Valid @RequestBody ResenasDTO dto) { // Endpoint que actualiza una reseña por su ID con los datos recibidos en el cuerpo.
        // @PathVariable Long id vincula el valor de {id} en la URL al parámetro id del método.
        // @Valid valida el DTO de entrada antes de procesar la actualización.
        // @RequestBody ResenasDTO dto deserializa el JSON del cuerpo de la petición en un objeto ResenasDTO con los nuevos datos.
        ResenasDTO resenaActualizada = resenasService.actualizar(id, dto); // Llama al servicio para actualizar la reseña aplicando las validaciones de negocio.
        return ResponseEntity.ok(resenaActualizada); // Devuelve HTTP 200 OK con la reseña actualizada en el cuerpo.
    }

    // @DeleteMapping("/{id}") expone DELETE /api/resenas/{id} para eliminar una reseña por su ID.
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) { // Endpoint que elimina una reseña de la base de datos por su ID.
        // @PathVariable Long id vincula el valor de {id} en la URL al parámetro id del método.
        resenasService.eliminar(id); // Llama al servicio para eliminar la reseña físicamente de la base de datos.
        return ResponseEntity.noContent().build(); // Devuelve HTTP 204 No Content indicando que la operación se realizó correctamente pero no hay cuerpo de respuesta.
    }
}
