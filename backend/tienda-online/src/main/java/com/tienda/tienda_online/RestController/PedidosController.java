package com.tienda.tienda_online.RestController; // Declara el paquete al que pertenece este controlador REST.

import com.tienda.tienda_online.Dtos.PedidosDTO; // Importa el DTO que transporta los datos de pedido entre cliente y backend.
import com.tienda.tienda_online.Service.PedidosService; // Importa el servicio de lógica de negocio de pedidos.
import jakarta.validation.Valid; // Importa @Valid para validar los DTOs de entrada según las restricciones definidas.
import org.springframework.http.ResponseEntity; // Importa ResponseEntity para construir respuestas HTTP con código de estado y cuerpo.
import org.springframework.web.bind.annotation.*; // Importa todas las anotaciones de Spring MVC para endpoints REST.
import java.util.List; // Importa List para trabajar con colecciones de elementos en las respuestas.

@RestController // @RestController indica que esta clase expone endpoints REST y serializa los objetos devueltos a JSON automáticamente.
@RequestMapping("/api/pedidos") // @RequestMapping define la ruta base de este controlador: todas las rutas comenzarán con /api/pedidos.
public class PedidosController {

    private final PedidosService pedidosService; // Atributo final que almacena la referencia al servicio de pedidos.

    // Constructor que recibe el servicio; Spring lo inyecta automáticamente al crear el controlador.
    public PedidosController(PedidosService pedidosService) {
        this.pedidosService = pedidosService; // Asigna el servicio inyectado al atributo de la clase para usarlo en los endpoints.
    }

    // @GetMapping expone GET /api/pedidos para listar todos los pedidos registrados.
    @GetMapping
    public ResponseEntity<List<PedidosDTO>> listarTodos() { // Endpoint que devuelve la lista completa de pedidos.
        List<PedidosDTO> pedidos = pedidosService.listarTodos(); // Llama al servicio para obtener todos los pedidos convertidos a DTO.
        return ResponseEntity.ok(pedidos); // Devuelve HTTP 200 OK con la lista de pedidos en el cuerpo de la respuesta.
    }

    // @GetMapping("/{id}") expone GET /api/pedidos/{id} para buscar un pedido por su ID.
    @GetMapping("/{id}")
    public ResponseEntity<PedidosDTO> buscarPorId(@PathVariable Long id) { // Endpoint que busca un pedido por su ID recibido en la URL.
        // @PathVariable Long id vincula el valor de {id} en la URL al parámetro id del método.
        PedidosDTO pedido = pedidosService.buscarPorId(id); // Llama al servicio para buscar el pedido por ID.
        return ResponseEntity.ok(pedido); // Devuelve HTTP 200 OK con el pedido encontrado en el cuerpo.
    }

    // @GetMapping("/referencia/{referencia}") expone GET /api/pedidos/referencia/{referencia} para buscar un pedido por su referencia única.
    @GetMapping("/referencia/{referencia}")
    public ResponseEntity<PedidosDTO> buscarPorReferencia(@PathVariable String referencia) { // Endpoint que busca un pedido por su referencia única (por ejemplo, MAR-XXXXXX) para seguimiento.
        // @PathVariable String referencia vincula el valor de {referencia} en la URL al parámetro referencia del método.
        PedidosDTO pedido = pedidosService.buscarPorReferencia(referencia); // Llama al servicio para buscar el pedido por referencia.
        return ResponseEntity.ok(pedido); // Devuelve HTTP 200 OK con el pedido encontrado en el cuerpo.
    }

    // @GetMapping("/usuario/{usuarioId}") expone GET /api/pedidos/usuario/{usuarioId} para listar el historial de pedidos de un usuario.
    @GetMapping("/usuario/{usuarioId}")
    public ResponseEntity<List<PedidosDTO>> listarPorUsuario(@PathVariable Long usuarioId) { // Endpoint que lista el historial de pedidos de un usuario del más reciente al más antiguo.
        // @PathVariable Long usuarioId vincula el valor de {usuarioId} en la URL al parámetro usuarioId del método.
        List<PedidosDTO> pedidos = pedidosService.listarPorUsuario(usuarioId); // Llama al servicio para obtener los pedidos del usuario ordenados por fecha de creación descendente.
        return ResponseEntity.ok(pedidos); // Devuelve HTTP 200 OK con la lista de pedidos del usuario en el cuerpo.
    }

    // @GetMapping("/estado/{estado}") expone GET /api/pedidos/estado/{estado} para listar pedidos por estado.
    @GetMapping("/estado/{estado}")
    public ResponseEntity<List<PedidosDTO>> listarPorEstado(@PathVariable String estado) { // Endpoint que lista los pedidos en un estado concreto (PENDIENTE, APROBADO, etc.) del más reciente al más antiguo.
        // @PathVariable String estado vincula el valor de {estado} en la URL al parámetro estado del método.
        List<PedidosDTO> pedidos = pedidosService.listarPorEstado(estado); // Llama al servicio para obtener los pedidos con ese estado ordenados por fecha descendente.
        return ResponseEntity.ok(pedidos); // Devuelve HTTP 200 OK con la lista de pedidos en ese estado en el cuerpo.
    }

    // @PostMapping expone POST /api/pedidos para crear un nuevo pedido.
    @PostMapping
    public ResponseEntity<PedidosDTO> crear(@Valid @RequestBody PedidosDTO dto) { // Endpoint que crea un pedido a partir del JSON recibido en el cuerpo de la solicitud.
        // @Valid valida el DTO de entrada (@NotBlank, @NotNull, @PositiveOrZero, @Email, etc.) antes de ejecutar el método.
        // @RequestBody PedidosDTO dto deserializa el JSON del cuerpo de la petición en un objeto PedidosDTO.
        PedidosDTO pedidoCreado = pedidosService.crear(dto); // Llama al servicio para crear el pedido aplicando las validaciones de negocio.
        return ResponseEntity.status(org.springframework.http.HttpStatus.CREATED).body(pedidoCreado); // Devuelve HTTP 201 Created con el pedido creado en el cuerpo.
    }

    // @PutMapping("/{id}") expone PUT /api/pedidos/{id} para actualizar un pedido existente.
    @PutMapping("/{id}")
    public ResponseEntity<PedidosDTO> actualizar(@PathVariable Long id, @Valid @RequestBody PedidosDTO dto) { // Endpoint que actualiza un pedido por su ID con los datos recibidos en el cuerpo.
        // @PathVariable Long id vincula el valor de {id} en la URL al parámetro id del método.
        // @Valid valida el DTO de entrada antes de procesar la actualización.
        // @RequestBody PedidosDTO dto deserializa el JSON del cuerpo de la petición en un objeto PedidosDTO con los nuevos datos.
        PedidosDTO pedidoActualizado = pedidosService.actualizar(id, dto); // Llama al servicio para actualizar el pedido aplicando las validaciones de negocio.
        return ResponseEntity.ok(pedidoActualizado); // Devuelve HTTP 200 OK con el pedido actualizado en el cuerpo.
    }

    // @DeleteMapping("/{id}") expone DELETE /api/pedidos/{id} para eliminar un pedido por su ID.
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) { // Endpoint que elimina un pedido de la base de datos por su ID.
        // @PathVariable Long id vincula el valor de {id} en la URL al parámetro id del método.
        pedidosService.eliminar(id); // Llama al servicio para eliminar el pedido físicamente de la base de datos.
        return ResponseEntity.noContent().build(); // Devuelve HTTP 204 No Content indicando que la operación se realizó correctamente pero no hay cuerpo de respuesta.
    }
}
