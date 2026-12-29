package com.tienda.tienda_online.RestController; // Declara el paquete al que pertenece este controlador REST.

import com.tienda.tienda_online.Dtos.Producto_ColoresDTO; // Importa el DTO que transporta los datos de color de producto.
import com.tienda.tienda_online.Service.Producto_ColoresService; // Importa el servicio de lógica de negocio de colores de producto.
import jakarta.validation.Valid; // Importa @Valid para validar los DTOs de entrada según las restricciones definidas.
import org.springframework.http.ResponseEntity; // Importa ResponseEntity para construir respuestas HTTP con código de estado y cuerpo.
import org.springframework.web.bind.annotation.*; // Importa todas las anotaciones de Spring MVC para endpoints REST.
import java.util.List; // Importa List para trabajar con colecciones de elementos en las respuestas.

@RestController // @RestController indica que esta clase expone endpoints REST y serializa los objetos devueltos a JSON automáticamente.
@RequestMapping("/api/producto-colores") // @RequestMapping define la ruta base de este controlador: todas las rutas comenzarán con /api/producto-colores.
public class Producto_ColoresController {

    private final Producto_ColoresService productoColoresService; // Atributo final que almacena la referencia al servicio de colores de producto.

    // Constructor que recibe el servicio; Spring lo inyecta automáticamente al crear el controlador.
    public Producto_ColoresController(Producto_ColoresService productoColoresService) {
        this.productoColoresService = productoColoresService; // Asigna el servicio inyectado al atributo de la clase para usarlo en los endpoints.
    }

    // @GetMapping expone GET /api/producto-colores para listar todos los colores de producto registrados.
    @GetMapping
    public ResponseEntity<List<Producto_ColoresDTO>> listarTodos() { // Endpoint que devuelve la lista completa de colores de producto.
        List<Producto_ColoresDTO> colores = productoColoresService.listarTodos(); // Llama al servicio para obtener todos los colores convertidos a DTO.
        return ResponseEntity.ok(colores); // Devuelve HTTP 200 OK con la lista de colores en el cuerpo de la respuesta.
    }

    // @GetMapping("/{id}") expone GET /api/producto-colores/{id} para buscar un color de producto por su ID.
    @GetMapping("/{id}")
    public ResponseEntity<Producto_ColoresDTO> buscarPorId(@PathVariable Long id) { // Endpoint que busca un color de producto por su ID recibido en la URL.
        // @PathVariable Long id vincula el valor de {id} en la URL al parámetro id del método.
        Producto_ColoresDTO color = productoColoresService.buscarPorId(id); // Llama al servicio para buscar el color por ID.
        return ResponseEntity.ok(color); // Devuelve HTTP 200 OK con el color encontrado en el cuerpo.
    }

    // @GetMapping("/producto/{productoId}") expone GET /api/producto-colores/producto/{productoId} para listar los colores de un producto.
    @GetMapping("/producto/{productoId}")
    public ResponseEntity<List<Producto_ColoresDTO>> listarPorProducto(@PathVariable String productoId) { // Endpoint que lista los colores disponibles de un producto ordenados para el selector.
        // @PathVariable String productoId vincula el valor de {productoId} en la URL al parámetro productoId del método.
        List<Producto_ColoresDTO> colores = productoColoresService.listarPorProducto(productoId); // Llama al servicio para obtener los colores del producto ordenados por orden de visualización.
        return ResponseEntity.ok(colores); // Devuelve HTTP 200 OK con la lista de colores del producto en el cuerpo.
    }

    // @PostMapping expone POST /api/producto-colores para crear un nuevo color de producto.
    @PostMapping
    public ResponseEntity<Producto_ColoresDTO> crear(@Valid @RequestBody Producto_ColoresDTO dto) { // Endpoint que crea un color de producto a partir del JSON recibido en el cuerpo de la solicitud.
        // @Valid valida el DTO de entrada (@NotBlank, @Pattern, @PositiveOrZero, etc.) antes de ejecutar el método.
        // @RequestBody Producto_ColoresDTO dto deserializa el JSON del cuerpo de la petición en un objeto Producto_ColoresDTO.
        Producto_ColoresDTO colorCreado = productoColoresService.crear(dto); // Llama al servicio para crear el color de producto aplicando las validaciones de negocio.
        return ResponseEntity.status(org.springframework.http.HttpStatus.CREATED).body(colorCreado); // Devuelve HTTP 201 Created con el color creado en el cuerpo.
    }

    // @PutMapping("/{id}") expone PUT /api/producto-colores/{id} para actualizar un color de producto existente.
    @PutMapping("/{id}")
    public ResponseEntity<Producto_ColoresDTO> actualizar(@PathVariable Long id, @Valid @RequestBody Producto_ColoresDTO dto) { // Endpoint que actualiza un color de producto por su ID con los datos recibidos en el cuerpo.
        // @PathVariable Long id vincula el valor de {id} en la URL al parámetro id del método.
        // @Valid valida el DTO de entrada antes de procesar la actualización.
        // @RequestBody Producto_ColoresDTO dto deserializa el JSON del cuerpo de la petición en un objeto Producto_ColoresDTO con los nuevos datos.
        Producto_ColoresDTO colorActualizado = productoColoresService.actualizar(id, dto); // Llama al servicio para actualizar el color de producto aplicando las validaciones de negocio.
        return ResponseEntity.ok(colorActualizado); // Devuelve HTTP 200 OK con el color de producto actualizado en el cuerpo.
    }

    // @DeleteMapping("/{id}") expone DELETE /api/producto-colores/{id} para eliminar un color de producto por su ID.
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) { // Endpoint que elimina un color de producto de la base de datos por su ID.
        // @PathVariable Long id vincula el valor de {id} en la URL al parámetro id del método.
        productoColoresService.eliminar(id); // Llama al servicio para eliminar el color de producto físicamente de la base de datos.
        return ResponseEntity.noContent().build(); // Devuelve HTTP 204 No Content indicando que la operación se realizó correctamente pero no hay cuerpo de respuesta.
    }
}
