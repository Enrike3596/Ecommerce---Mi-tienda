package com.tienda.tienda_online.RestController; // Declara el paquete al que pertenece este controlador REST.

import com.tienda.tienda_online.Dtos.UsuariosDTO; // Importa el DTO que transporta los datos del usuario entre cliente y backend.
import com.tienda.tienda_online.Service.UsuariosService; // Importa el servicio de lógica de negocio de usuarios.
import jakarta.validation.Valid; // Importa @Valid para validar los DTOs de entrada según las restricciones definidas (NotBlank, Email, Size, etc.).
import org.springframework.http.ResponseEntity; // Importa ResponseEntity para construir respuestas HTTP con código de estado, encabezados y cuerpo.
import org.springframework.web.bind.annotation.*; // Importa todas las anotaciones de Spring MVC para endpoints REST (@RestController, @RequestMapping, @GetMapping, @PostMapping, etc.).
import java.util.List; // Importa List para trabajar con colecciones de elementos en las respuestas.

@RestController // @RestController combina @Controller y @ResponseBody: indica que esta clase expone endpoints REST y serializa los objetos devueltos a JSON automáticamente.
@RequestMapping("/api/usuarios") // @RequestMapping define la ruta base de este controlador: todas las rutas comenzarán con /api/usuarios.
public class UsuariosController {

    private final UsuariosService usuariosService; // Atributo final que almacena la referencia al servicio de usuarios (final = se asigna una sola vez).

    // Constructor que recibe el servicio; Spring lo inyecta automáticamente al crear el controlador (inyección de dependencias por constructor).
    public UsuariosController(UsuariosService usuariosService) {
        this.usuariosService = usuariosService; // Asigna el servicio inyectado al atributo de la clase para usarlo en los endpoints.
    }

    // @GetMapping sin ruta expone GET /api/usuarios para listar todos los usuarios.
    @GetMapping
    public ResponseEntity<List<UsuariosDTO>> listarTodos() { // Endpoint que devuelve la lista completa de usuarios registrados.
        List<UsuariosDTO> usuarios = usuariosService.listarTodos(); // Llama al servicio para obtener todos los usuarios convertidos a DTO.
        return ResponseEntity.ok(usuarios); // Devuelve HTTP 200 OK con la lista de usuarios en el cuerpo de la respuesta.
    }

    // @GetMapping("/{id}") expone GET /api/usuarios/{id} para buscar un usuario por su ID.
    @GetMapping("/{id}")
    public ResponseEntity<UsuariosDTO> buscarPorId(@PathVariable Long id) { // Endpoint que busca un usuario por su ID recibido en la URL.
        // @PathVariable Long id vincula el valor de {id} en la URL al parámetro id del método.
        UsuariosDTO usuario = usuariosService.buscarPorId(id); // Llama al servicio para buscar el usuario por ID.
        return ResponseEntity.ok(usuario); // Devuelve HTTP 200 OK con el usuario encontrado en el cuerpo.
    }

    // @GetMapping("/email") expone GET /api/usuarios/email?email=... para buscar un usuario por correo electrónico.
    @GetMapping("/email")
    public ResponseEntity<UsuariosDTO> buscarPorEmail(@RequestParam String email) { // Endpoint que busca un usuario por su correo electrónico recibido como parámetro de consulta.
        // @RequestParam String email vincula el parámetro de consulta ?email=... al parámetro email del método.
        UsuariosDTO usuario = usuariosService.buscarPorEmail(email); // Llama al servicio para buscar el usuario por email.
        return ResponseEntity.ok(usuario); // Devuelve HTTP 200 OK con el usuario encontrado en el cuerpo.
    }

    // @PostMapping expone POST /api/usuarios para crear un nuevo usuario.
    @PostMapping
    public ResponseEntity<UsuariosDTO> crear(@Valid @RequestBody UsuariosDTO dto) { // Endpoint que crea un usuario a partir del JSON recibido en el cuerpo de la solicitud.
        // @Valid valida el DTO de entrada según las restricciones (@NotBlank, @Email, @Size, etc.) antes de ejecutar el método.
        // @RequestBody UsuariosDTO dto deserializa el JSON del cuerpo de la petición en un objeto UsuariosDTO.
        UsuariosDTO usuarioCreado = usuariosService.crear(dto); // Llama al servicio para crear el usuario aplicando las validaciones de negocio.
        return ResponseEntity.status(org.springframework.http.HttpStatus.CREATED).body(usuarioCreado); // Devuelve HTTP 201 Created con el usuario creado en el cuerpo.
    }

    // @PutMapping("/{id}") expone PUT /api/usuarios/{id} para actualizar un usuario existente.
    @PutMapping("/{id}")
    public ResponseEntity<UsuariosDTO> actualizar(@PathVariable Long id, @Valid @RequestBody UsuariosDTO dto) { // Endpoint que actualiza un usuario por su ID con los datos recibidos en el cuerpo.
        // @PathVariable Long id vincula el valor de {id} en la URL al parámetro id del método.
        // @Valid valida el DTO de entrada antes de procesar la actualización.
        // @RequestBody UsuariosDTO dto deserializa el JSON del cuerpo de la petición en un objeto UsuariosDTO con los nuevos datos.
        UsuariosDTO usuarioActualizado = usuariosService.actualizar(id, dto); // Llama al servicio para actualizar el usuario aplicando las validaciones de negocio.
        return ResponseEntity.ok(usuarioActualizado); // Devuelve HTTP 200 OK con el usuario actualizado en el cuerpo.
    }

    // @DeleteMapping("/{id}") expone DELETE /api/usuarios/{id} para eliminar un usuario por su ID.
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) { // Endpoint que elimina un usuario de la base de datos por su ID.
        // @PathVariable Long id vincula el valor de {id} en la URL al parámetro id del método.
        usuariosService.eliminar(id); // Llama al servicio para eliminar el usuario físicamente de la base de datos.
        return ResponseEntity.noContent().build(); // Devuelve HTTP 204 No Content indicando que la operación se realizó correctamente pero no hay cuerpo de respuesta.
    }

    // @PatchMapping("/{id}/desactivar") expone PATCH /api/usuarios/{id}/desactivar para desactivar lógicamente un usuario.
    @PatchMapping("/{id}/desactivar")
    public ResponseEntity<UsuariosDTO> desactivar(@PathVariable Long id) { // Endpoint que desactiva la cuenta de un usuario estableciendo activo = false sin borrar el registro.
        // @PathVariable Long id vincula el valor de {id} en la URL al parámetro id del método.
        UsuariosDTO usuarioDesactivado = usuariosService.desactivar(id); // Llama al servicio para realizar el borrado lógico del usuario.
        return ResponseEntity.ok(usuarioDesactivado); // Devuelve HTTP 200 OK con el usuario desactivado en el cuerpo.
    }
}
