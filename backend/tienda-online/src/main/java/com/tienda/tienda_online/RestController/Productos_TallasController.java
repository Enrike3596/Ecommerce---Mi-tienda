package com.tienda.tienda_online.RestController; // Declara el paquete al que pertenece este controlador REST.

import com.tienda.tienda_online.Dtos.Productos_TallasDTO; // Importa el DTO que transporta los datos de talla de producto.
import com.tienda.tienda_online.Service.Productos_TallasService; // Importa el servicio de lógica de negocio de tallas de producto.
import jakarta.validation.Valid; // Importa @Valid para validar los DTOs de entrada según las restricciones definidas.
import org.springframework.http.ResponseEntity; // Importa ResponseEntity para construir respuestas HTTP con código de estado y cuerpo.
import org.springframework.web.bind.annotation.*; // Importa todas las anotaciones de Spring MVC para endpoints REST.
import java.util.List; // Importa List para trabajar con colecciones de elementos en las respuestas.

@RestController // @RestController indica que esta clase expone endpoints REST y serializa los objetos devueltos a JSON automáticamente.
@RequestMapping("/api/productos-tallas") // @RequestMapping define la ruta base de este controlador: todas las rutas comenzarán con /api/productos-tallas.
public class Productos_TallasController {

    private final Productos_TallasService productosTallasService; // Atributo final que almacena la referencia al servicio de tallas de producto.

    // Constructor que recibe el servicio; Spring lo inyecta automáticamente al crear el controlador.
    public Productos_TallasController(Productos_TallasService productosTallasService) {
        this.productosTallasService = productosTallasService; // Asigna el servicio inyectado al atributo de la clase para usarlo en los endpoints.
    }

    // @GetMapping expone GET /api/productos-tallas para listar todas las tallas de producto registradas.
    @GetMapping
    public ResponseEntity<List<Productos_TallasDTO>> listarTodos() { // Endpoint que devuelve la lista completa de tallas de producto.
        List<Productos_TallasDTO> tallas = productosTallasService.listarTodos(); // Llama al servicio para obtener todas las tallas convertidas a DTO.
        return ResponseEntity.ok(tallas); // Devuelve HTTP 200 OK con la lista de tallas en el cuerpo de la respuesta.
    }

    // @GetMapping("/{id}") expone GET /api/productos-tallas/{id} para buscar una talla de producto por su ID.
    @GetMapping("/{id}")
    public ResponseEntity<Productos_TallasDTO> buscarPorId(@PathVariable Long id) { // Endpoint que busca una talla de producto por su ID recibido en la URL.
        // @PathVariable Long id vincula el valor de {id} en la URL al parámetro id del método.
        Productos_TallasDTO talla = productosTallasService.buscarPorId(id); // Llama al servicio para buscar la talla por ID.
        return ResponseEntity.ok(talla); // Devuelve HTTP 200 OK con la talla encontrada en el cuerpo.
    }

    // @GetMapping("/producto/{productoId}") expone GET /api/productos-tallas/producto/{productoId} para listar las tallas de un producto.
    @GetMapping("/producto/{productoId}")
    public ResponseEntity<List<Productos_TallasDTO>> listarPorProducto(@PathVariable String productoId) { // Endpoint que lista las tallas disponibles de un producto en el orden configurado.
        // @PathVariable String productoId vincula el valor de {productoId} en la URL al parámetro productoId del método.
        List<Productos_TallasDTO> tallas = productosTallasService.listarPorProducto(productoId); // Llama al servicio para obtener las tallas del producto ordenadas por orden de visualización.
        return ResponseEntity.ok(tallas); // Devuelve HTTP 200 OK con la lista de tallas del producto en el cuerpo.
    }

    // @GetMapping("/buscar") expone GET /api/productos-tallas/buscar?productoId=...&talla=... para buscar una talla específica de un producto.
    @GetMapping("/buscar")
    public ResponseEntity<Productos_TallasDTO> buscarPorProductoYTalla(@RequestParam String productoId, @RequestParam String talla) { // Endpoint que busca una talla específica de un producto sin distinguir mayúsculas ni minúsculas.
        // @RequestParam String productoId vincula el parámetro de consulta ?productoId=... al parámetro productoId del método.
        // @RequestParam String talla vincula el parámetro de consulta ?talla=... al parámetro talla del método.
        Productos_TallasDTO tallaEncontrada = productosTallasService.buscarPorProductoYTalla(productoId, talla); // Llama al servicio para buscar la talla específica del producto.
        return ResponseEntity.ok(tallaEncontrada); // Devuelve HTTP 200 OK con la talla encontrada en el cuerpo.
    }

    // @PostMapping expone POST /api/productos-tallas para crear una nueva talla de producto.
    @PostMapping
    public ResponseEntity<Productos_TallasDTO> crear(@Valid @RequestBody Productos_TallasDTO dto) { // Endpoint que crea una talla de producto a partir del JSON recibido en el cuerpo de la solicitud.
        // @Valid valida el DTO de entrada (@NotBlank, @PositiveOrZero, etc.) antes de ejecutar el método.
        // @RequestBody Productos_TallasDTO dto deserializa el JSON del cuerpo de la petición en un objeto Productos_TallasDTO.
        Productos_TallasDTO tallaCreada = productosTallasService.crear(dto); // Llama al servicio para crear la talla de producto aplicando las validaciones de negocio.
        return ResponseEntity.status(org.springframework.http.HttpStatus.CREATED).body(tallaCreada); // Devuelve HTTP 201 Created con la talla creada en el cuerpo.
    }

    // @PutMapping("/{id}") expone PUT /api/productos-tallas/{id} para actualizar una talla de producto existente.
    @PutMapping("/{id}")
    public ResponseEntity<Productos_TallasDTO> actualizar(@PathVariable Long id, @Valid @RequestBody Productos_TallasDTO dto) { // Endpoint que actualiza una talla de producto por su ID con los datos recibidos en el cuerpo.
        // @PathVariable Long id vincula el valor de {id} en la URL al parámetro id del método.
        // @Valid valida el DTO de entrada antes de procesar la actualización.
        // @RequestBody Productos_TallasDTO dto deserializa el JSON del cuerpo de la petición en un objeto Productos_TallasDTO con los nuevos datos.
        Productos_TallasDTO tallaActualizada = productosTallasService.actualizar(id, dto); // Llama al servicio para actualizar la talla de producto aplicando las validaciones de negocio.
        return ResponseEntity.ok(tallaActualizada); // Devuelve HTTP 200 OK con la talla de producto actualizada en el cuerpo.
    }

    // @DeleteMapping("/{id}") expone DELETE /api/productos-tallas/{id} para eliminar una talla de producto por su ID.
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) { // Endpoint que elimina una talla de producto de la base de datos por su ID.
        // @PathVariable Long id vincula el valor de {id} en la URL al parámetro id del método.
        productosTallasService.eliminar(id); // Llama al servicio para eliminar la talla de producto físicamente de la base de datos.
        return ResponseEntity.noContent().build(); // Devuelve HTTP 204 No Content indicando que la operación se realizó correctamente pero no hay cuerpo de respuesta.
    }
}
