package com.tienda.tienda_online.RestController; // Declara el paquete al que pertenece este controlador REST.

import com.tienda.tienda_online.Dtos.PagosDTO; // Importa el DTO que transporta los datos de pago entre cliente y backend.
import com.tienda.tienda_online.Service.PagosService; // Importa el servicio de lógica de negocio de pagos.
import jakarta.validation.Valid; // Importa @Valid para validar los DTOs de entrada según las restricciones definidas.
import org.springframework.http.ResponseEntity; // Importa ResponseEntity para construir respuestas HTTP con código de estado y cuerpo.
import org.springframework.web.bind.annotation.*; // Importa todas las anotaciones de Spring MVC para endpoints REST.
import java.util.List; // Importa List para trabajar con colecciones de elementos en las respuestas.

@RestController // @RestController indica que esta clase expone endpoints REST y serializa los objetos devueltos a JSON automáticamente.
@RequestMapping("/api/pagos") // @RequestMapping define la ruta base de este controlador: todas las rutas comenzarán con /api/pagos.
public class PagosController {

    private final PagosService pagosService; // Atributo final que almacena la referencia al servicio de pagos.

    // Constructor que recibe el servicio; Spring lo inyecta automáticamente al crear el controlador.
    public PagosController(PagosService pagosService) {
        this.pagosService = pagosService; // Asigna el servicio inyectado al atributo de la clase para usarlo en los endpoints.
    }

    // @GetMapping expone GET /api/pagos para listar todos los pagos registrados.
    @GetMapping
    public ResponseEntity<List<PagosDTO>> listarTodos() { // Endpoint que devuelve la lista completa de pagos.
        List<PagosDTO> pagos = pagosService.listarTodos(); // Llama al servicio para obtener todos los pagos convertidos a DTO.
        return ResponseEntity.ok(pagos); // Devuelve HTTP 200 OK con la lista de pagos en el cuerpo de la respuesta.
    }

    // @GetMapping("/{id}") expone GET /api/pagos/{id} para buscar un pago por su ID.
    @GetMapping("/{id}")
    public ResponseEntity<PagosDTO> buscarPorId(@PathVariable Long id) { // Endpoint que busca un pago por su ID recibido en la URL.
        // @PathVariable Long id vincula el valor de {id} en la URL al parámetro id del método.
        PagosDTO pago = pagosService.buscarPorId(id); // Llama al servicio para buscar el pago por ID.
        return ResponseEntity.ok(pago); // Devuelve HTTP 200 OK con el pago encontrado en el cuerpo.
    }

    // @GetMapping("/pedido/{pedidoId}") expone GET /api/pagos/pedido/{pedidoId} para obtener el pago asociado a un pedido.
    @GetMapping("/pedido/{pedidoId}")
    public ResponseEntity<PagosDTO> buscarPorPedido(@PathVariable Long pedidoId) { // Endpoint que obtiene el pago asociado a un pedido (relación uno a uno) para consultar su estado.
        // @PathVariable Long pedidoId vincula el valor de {pedidoId} en la URL al parámetro pedidoId del método.
        PagosDTO pago = pagosService.buscarPorPedido(pedidoId); // Llama al servicio para buscar el pago asociado a ese pedido.
        return ResponseEntity.ok(pago); // Devuelve HTTP 200 OK con el pago encontrado en el cuerpo.
    }

    // @GetMapping("/estado/{estado}") expone GET /api/pagos/estado/{estado} para listar pagos por estado.
    @GetMapping("/estado/{estado}")
    public ResponseEntity<List<PagosDTO>> listarPorEstado(@PathVariable String estado) { // Endpoint que lista los pagos en un estado concreto (PENDIENTE, APROBADO, RECHAZADO) del más reciente al más antiguo.
        // @PathVariable String estado vincula el valor de {estado} en la URL al parámetro estado del método.
        List<PagosDTO> pagos = pagosService.listarPorEstado(estado); // Llama al servicio para obtener los pagos con ese estado ordenados por fecha descendente.
        return ResponseEntity.ok(pagos); // Devuelve HTTP 200 OK con la lista de pagos en ese estado en el cuerpo.
    }

    // @PostMapping expone POST /api/pagos para crear un nuevo pago.
    @PostMapping
    public ResponseEntity<PagosDTO> crear(@Valid @RequestBody PagosDTO dto) { // Endpoint que crea un pago a partir del JSON recibido en el cuerpo de la solicitud.
        // @Valid valida el DTO de entrada (@NotNull, @NotBlank, @PositiveOrZero, etc.) antes de ejecutar el método.
        // @RequestBody PagosDTO dto deserializa el JSON del cuerpo de la petición en un objeto PagosDTO.
        PagosDTO pagoCreado = pagosService.crear(dto); // Llama al servicio para crear el pago aplicando las validaciones de negocio.
        return ResponseEntity.status(org.springframework.http.HttpStatus.CREATED).body(pagoCreado); // Devuelve HTTP 201 Created con el pago creado en el cuerpo.
    }

    // @PutMapping("/{id}") expone PUT /api/pagos/{id} para actualizar un pago existente.
    @PutMapping("/{id}")
    public ResponseEntity<PagosDTO> actualizar(@PathVariable Long id, @Valid @RequestBody PagosDTO dto) { // Endpoint que actualiza un pago por su ID con los datos recibidos en el cuerpo.
        // @PathVariable Long id vincula el valor de {id} en la URL al parámetro id del método.
        // @Valid valida el DTO de entrada antes de procesar la actualización.
        // @RequestBody PagosDTO dto deserializa el JSON del cuerpo de la petición en un objeto PagosDTO con los nuevos datos.
        PagosDTO pagoActualizado = pagosService.actualizar(id, dto); // Llama al servicio para actualizar el pago aplicando las validaciones de negocio.
        return ResponseEntity.ok(pagoActualizado); // Devuelve HTTP 200 OK con el pago actualizado en el cuerpo.
    }

    // @DeleteMapping("/{id}") expone DELETE /api/pagos/{id} para eliminar un pago por su ID.
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) { // Endpoint que elimina un pago de la base de datos por su ID.
        // @PathVariable Long id vincula el valor de {id} en la URL al parámetro id del método.
        pagosService.eliminar(id); // Llama al servicio para eliminar el pago físicamente de la base de datos.
        return ResponseEntity.noContent().build(); // Devuelve HTTP 204 No Content indicando que la operación se realizó correctamente pero no hay cuerpo de respuesta.
    }
}
