package com.tienda.tienda_online.RestController; // Declara el paquete al que pertenece este controlador REST.

import com.tienda.tienda_online.Dtos.Productos_InventarioDTO; // Importa el DTO que transporta los datos de inventario de producto (variantes).
import com.tienda.tienda_online.Service.Productos_InventarioService; // Importa el servicio de lógica de negocio de inventario de producto.
import jakarta.validation.Valid; // Importa @Valid para validar los DTOs de entrada según las restricciones definidas.
import org.springframework.http.ResponseEntity; // Importa ResponseEntity para construir respuestas HTTP con código de estado y cuerpo.
import org.springframework.web.bind.annotation.*; // Importa todas las anotaciones de Spring MVC para endpoints REST.
import java.util.List; // Importa List para trabajar con colecciones de elementos en las respuestas.

@RestController // @RestController indica que esta clase expone endpoints REST y serializa los objetos devueltos a JSON automáticamente.
@RequestMapping("/api/producto-inventario") // @RequestMapping define la ruta base de este controlador: todas las rutas comenzarán con /api/producto-inventario.
public class Productos_InventarioController {

    private final Productos_InventarioService productosInventarioService; // Atributo final que almacena la referencia al servicio de inventario de producto.

    // Constructor que recibe el servicio; Spring lo inyecta automáticamente al crear el controlador.
    public Productos_InventarioController(Productos_InventarioService productosInventarioService) {
        this.productosInventarioService = productosInventarioService; // Asigna el servicio inyectado al atributo de la clase para usarlo en los endpoints.
    }

    // @GetMapping expone GET /api/producto-inventario para listar todos los registros de inventario de producto.
    @GetMapping
    public ResponseEntity<List<Productos_InventarioDTO>> listarTodos() { // Endpoint que devuelve la lista completa de registros de inventario de producto.
        List<Productos_InventarioDTO> inventarios = productosInventarioService.listarTodos(); // Llama al servicio para obtener todos los registros de inventario convertidos a DTO.
        return ResponseEntity.ok(inventarios); // Devuelve HTTP 200 OK con la lista de inventarios en el cuerpo de la respuesta.
    }

    // @GetMapping("/{id}") expone GET /api/producto-inventario/{id} para buscar un registro de inventario por su ID.
    @GetMapping("/{id}")
    public ResponseEntity<Productos_InventarioDTO> buscarPorId(@PathVariable Long id) { // Endpoint que busca un registro de inventario por su ID recibido en la URL.
        // @PathVariable Long id vincula el valor de {id} en la URL al parámetro id del método.
        Productos_InventarioDTO inventario = productosInventarioService.buscarPorId(id); // Llama al servicio para buscar el registro de inventario por ID.
        return ResponseEntity.ok(inventario); // Devuelve HTTP 200 OK con el registro de inventario encontrado en el cuerpo.
    }

    // @GetMapping("/variante") expone GET /api/producto-inventario/variante?productoId=...&tallaId=...&colorId=... para buscar la variante exacta de un producto.
    @GetMapping("/variante")
    public ResponseEntity<Productos_InventarioDTO> buscarVariante(@RequestParam String productoId, @RequestParam Long tallaId, @RequestParam Long colorId) { // Endpoint que busca la variante exacta de un producto según talla y color para consultar su stock.
        // @RequestParam String productoId vincula el parámetro de consulta ?productoId=... al parámetro productoId del método.
        // @RequestParam Long tallaId vincula el parámetro de consulta ?tallaId=... al parámetro tallaId del método.
        // @RequestParam Long colorId vincula el parámetro de consulta ?colorId=... al parámetro colorId del método.
        Productos_InventarioDTO variante = productosInventarioService.buscarVariante(productoId, tallaId, colorId); // Llama al servicio para buscar la variante exacta del producto.
        return ResponseEntity.ok(variante); // Devuelve HTTP 200 OK con la variante encontrada en el cuerpo.
    }

    // @GetMapping("/disponibles/{productoId}") expone GET /api/producto-inventario/disponibles/{productoId} para listar variantes disponibles de un producto.
    @GetMapping("/disponibles/{productoId}")
    public ResponseEntity<List<Productos_InventarioDTO>> listarDisponiblesPorProducto(@PathVariable String productoId) { // Endpoint que lista las variantes disponibles de un producto para validar compras.
        // @PathVariable String productoId vincula el valor de {productoId} en la URL al parámetro productoId del método.
        List<Productos_InventarioDTO> inventarios = productosInventarioService.listarDisponiblesPorProducto(productoId); // Llama al servicio para obtener las variantes disponibles del producto.
        return ResponseEntity.ok(inventarios); // Devuelve HTTP 200 OK con la lista de variantes disponibles en el cuerpo.
    }

    // @PostMapping expone POST /api/producto-inventario para crear un nuevo registro de inventario.
    @PostMapping
    public ResponseEntity<Productos_InventarioDTO> crear(@Valid @RequestBody Productos_InventarioDTO dto) { // Endpoint que crea un registro de inventario a partir del JSON recibido en el cuerpo de la solicitud.
        // @Valid valida el DTO de entrada (@NotBlank, @NotNull, @PositiveOrZero, etc.) antes de ejecutar el método.
        // @RequestBody Productos_InventarioDTO dto deserializa el JSON del cuerpo de la petición en un objeto Productos_InventarioDTO.
        Productos_InventarioDTO inventarioCreado = productosInventarioService.crear(dto); // Llama al servicio para crear el registro de inventario aplicando las validaciones de negocio.
        return ResponseEntity.status(org.springframework.http.HttpStatus.CREATED).body(inventarioCreado); // Devuelve HTTP 201 Created con el registro de inventario creado en el cuerpo.
    }

    // @PutMapping("/{id}") expone PUT /api/producto-inventario/{id} para actualizar un registro de inventario existente.
    @PutMapping("/{id}")
    public ResponseEntity<Productos_InventarioDTO> actualizar(@PathVariable Long id, @Valid @RequestBody Productos_InventarioDTO dto) { // Endpoint que actualiza un registro de inventario por su ID con los datos recibidos en el cuerpo.
        // @PathVariable Long id vincula el valor de {id} en la URL al parámetro id del método.
        // @Valid valida el DTO de entrada antes de procesar la actualización.
        // @RequestBody Productos_InventarioDTO dto deserializa el JSON del cuerpo de la petición en un objeto Productos_InventarioDTO con los nuevos datos.
        Productos_InventarioDTO inventarioActualizado = productosInventarioService.actualizar(id, dto); // Llama al servicio para actualizar el registro de inventario aplicando las validaciones de negocio.
        return ResponseEntity.ok(inventarioActualizado); // Devuelve HTTP 200 OK con el registro de inventario actualizado en el cuerpo.
    }

    // @DeleteMapping("/{id}") expone DELETE /api/producto-inventario/{id} para eliminar un registro de inventario por su ID.
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) { // Endpoint que elimina un registro de inventario de la base de datos por su ID.
        // @PathVariable Long id vincula el valor de {id} en la URL al parámetro id del método.
        productosInventarioService.eliminar(id); // Llama al servicio para eliminar el registro de inventario físicamente de la base de datos.
        return ResponseEntity.noContent().build(); // Devuelve HTTP 204 No Content indicando que la operación se realizó correctamente pero no hay cuerpo de respuesta.
    }
}
