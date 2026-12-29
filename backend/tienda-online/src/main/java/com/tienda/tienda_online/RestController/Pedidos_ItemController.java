package com.tienda.tienda_online.RestController; // Declara el paquete al que pertenece este controlador REST.

import com.tienda.tienda_online.Dtos.Pedidos_ItemDTO; // Importa el DTO que transporta los datos de ítem de pedido.
import com.tienda.tienda_online.Service.Pedidos_ItemService; // Importa el servicio de lógica de negocio de ítems de pedido.
import jakarta.validation.Valid; // Importa @Valid para validar los DTOs de entrada según las restricciones definidas.
import org.springframework.http.ResponseEntity; // Importa ResponseEntity para construir respuestas HTTP con código de estado y cuerpo.
import org.springframework.web.bind.annotation.*; // Importa todas las anotaciones de Spring MVC para endpoints REST.
import java.util.List; // Importa List para trabajar con colecciones de elementos en las respuestas.

@RestController // @RestController indica que esta clase expone endpoints REST y serializa los objetos devueltos a JSON automáticamente.
@RequestMapping("/api/pedido-items") // @RequestMapping define la ruta base de este controlador: todas las rutas comenzarán con /api/pedido-items.
public class Pedidos_ItemController {

    private final Pedidos_ItemService pedidosItemService; // Atributo final que almacena la referencia al servicio de ítems de pedido.

    // Constructor que recibe el servicio; Spring lo inyecta automáticamente al crear el controlador.
    public Pedidos_ItemController(Pedidos_ItemService pedidosItemService) {
        this.pedidosItemService = pedidosItemService; // Asigna el servicio inyectado al atributo de la clase para usarlo en los endpoints.
    }

    // @GetMapping expone GET /api/pedido-items para listar todos los ítems de pedido registrados.
    @GetMapping
    public ResponseEntity<List<Pedidos_ItemDTO>> listarTodos() { // Endpoint que devuelve la lista completa de ítems de pedido.
        List<Pedidos_ItemDTO> items = pedidosItemService.listarTodos(); // Llama al servicio para obtener todos los ítems convertidos a DTO.
        return ResponseEntity.ok(items); // Devuelve HTTP 200 OK con la lista de ítems en el cuerpo de la respuesta.
    }

    // @GetMapping("/{id}") expone GET /api/pedido-items/{id} para buscar un ítem de pedido por su ID.
    @GetMapping("/{id}")
    public ResponseEntity<Pedidos_ItemDTO> buscarPorId(@PathVariable Long id) { // Endpoint que busca un ítem de pedido por su ID recibido en la URL.
        // @PathVariable Long id vincula el valor de {id} en la URL al parámetro id del método.
        Pedidos_ItemDTO item = pedidosItemService.buscarPorId(id); // Llama al servicio para buscar el ítem por ID.
        return ResponseEntity.ok(item); // Devuelve HTTP 200 OK con el ítem encontrado en el cuerpo.
    }

    // @GetMapping("/pedido/{pedidoId}") expone GET /api/pedido-items/pedido/{pedidoId} para listar los ítems de un pedido.
    @GetMapping("/pedido/{pedidoId}")
    public ResponseEntity<List<Pedidos_ItemDTO>> listarPorPedido(@PathVariable Long pedidoId) { // Endpoint que lista los ítems que componen un pedido para calcular totales y mostrar su detalle.
        // @PathVariable Long pedidoId vincula el valor de {pedidoId} en la URL al parámetro pedidoId del método.
        List<Pedidos_ItemDTO> items = pedidosItemService.listarPorPedido(pedidoId); // Llama al servicio para obtener los ítems asociados a ese pedido.
        return ResponseEntity.ok(items); // Devuelve HTTP 200 OK con la lista de ítems del pedido en el cuerpo.
    }

    // @GetMapping("/producto/{productoId}") expone GET /api/pedido-items/producto/{productoId} para listar los ítems vendidos de un producto.
    @GetMapping("/producto/{productoId}")
    public ResponseEntity<List<Pedidos_ItemDTO>> listarPorProducto(@PathVariable String productoId) { // Endpoint que lista los ítems vendidos de un producto para reportes o historial de ventas.
        // @PathVariable String productoId vincula el valor de {productoId} en la URL al parámetro productoId del método.
        List<Pedidos_ItemDTO> items = pedidosItemService.listarPorProducto(productoId); // Llama al servicio para obtener los ítems vendidos de ese producto.
        return ResponseEntity.ok(items); // Devuelve HTTP 200 OK con la lista de ítems del producto en el cuerpo.
    }

    // @PostMapping expone POST /api/pedido-items para crear un nuevo ítem de pedido.
    @PostMapping
    public ResponseEntity<Pedidos_ItemDTO> crear(@Valid @RequestBody Pedidos_ItemDTO dto) { // Endpoint que crea un ítem de pedido a partir del JSON recibido en el cuerpo de la solicitud.
        // @Valid valida el DTO de entrada (@NotNull, @NotBlank, @Min, @PositiveOrZero, etc.) antes de ejecutar el método.
        // @RequestBody Pedidos_ItemDTO dto deserializa el JSON del cuerpo de la petición en un objeto Pedidos_ItemDTO.
        Pedidos_ItemDTO itemCreado = pedidosItemService.crear(dto); // Llama al servicio para crear el ítem de pedido aplicando las validaciones de negocio.
        return ResponseEntity.status(org.springframework.http.HttpStatus.CREATED).body(itemCreado); // Devuelve HTTP 201 Created con el ítem creado en el cuerpo.
    }

    // @PutMapping("/{id}") expone PUT /api/pedido-items/{id} para actualizar un ítem de pedido existente.
    @PutMapping("/{id}")
    public ResponseEntity<Pedidos_ItemDTO> actualizar(@PathVariable Long id, @Valid @RequestBody Pedidos_ItemDTO dto) { // Endpoint que actualiza un ítem de pedido por su ID con los datos recibidos en el cuerpo.
        // @PathVariable Long id vincula el valor de {id} en la URL al parámetro id del método.
        // @Valid valida el DTO de entrada antes de procesar la actualización.
        // @RequestBody Pedidos_ItemDTO dto deserializa el JSON del cuerpo de la petición en un objeto Pedidos_ItemDTO con los nuevos datos.
        Pedidos_ItemDTO itemActualizado = pedidosItemService.actualizar(id, dto); // Llama al servicio para actualizar el ítem de pedido aplicando las validaciones de negocio.
        return ResponseEntity.ok(itemActualizado); // Devuelve HTTP 200 OK con el ítem de pedido actualizado en el cuerpo.
    }

    // @DeleteMapping("/{id}") expone DELETE /api/pedido-items/{id} para eliminar un ítem de pedido por su ID.
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) { // Endpoint que elimina un ítem de pedido de la base de datos por su ID.
        // @PathVariable Long id vincula el valor de {id} en la URL al parámetro id del método.
        pedidosItemService.eliminar(id); // Llama al servicio para eliminar el ítem de pedido físicamente de la base de datos.
        return ResponseEntity.noContent().build(); // Devuelve HTTP 204 No Content indicando que la operación se realizó correctamente pero no hay cuerpo de respuesta.
    }
}
