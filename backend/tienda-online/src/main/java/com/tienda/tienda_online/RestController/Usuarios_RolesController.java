package com.tienda.tienda_online.RestController; // Declara el paquete al que pertenece este controlador REST.

import com.tienda.tienda_online.Dtos.Usuarios_RolesDTO; // Importa el DTO que transporta la asignación de un rol a un usuario.
import com.tienda.tienda_online.Service.Usuarios_RolesService; // Importa el servicio de lógica de negocio de la relación usuario-rol.
import jakarta.validation.Valid; // Importa @Valid para validar los DTOs de entrada según las restricciones definidas.
import org.springframework.http.ResponseEntity; // Importa ResponseEntity para construir respuestas HTTP con código de estado y cuerpo.
import org.springframework.web.bind.annotation.*; // Importa todas las anotaciones de Spring MVC para endpoints REST.
import java.util.List; // Importa List para trabajar con colecciones de elementos en las respuestas.

@RestController // @RestController indica que esta clase expone endpoints REST y serializa los objetos devueltos a JSON automáticamente.
@RequestMapping("/api/usuarios-roles") // @RequestMapping define la ruta base de este controlador: todas las rutas comenzarán con /api/usuarios-roles.
public class Usuarios_RolesController {

    private final Usuarios_RolesService usuariosRolesService; // Atributo final que almacena la referencia al servicio de asignación usuario-rol.

    // Constructor que recibe el servicio; Spring lo inyecta automáticamente al crear el controlador.
    public Usuarios_RolesController(Usuarios_RolesService usuariosRolesService) {
        this.usuariosRolesService = usuariosRolesService; // Asigna el servicio inyectado al atributo de la clase para usarlo en los endpoints.
    }

    // @GetMapping expone GET /api/usuarios-roles para listar todas las asignaciones usuario-rol registradas.
    @GetMapping
    public ResponseEntity<List<Usuarios_RolesDTO>> listarTodos() { // Endpoint que devuelve la lista completa de asignaciones usuario-rol.
        List<Usuarios_RolesDTO> asignaciones = usuariosRolesService.listarTodos(); // Llama al servicio para obtener todas las asignaciones convertidas a DTO.
        return ResponseEntity.ok(asignaciones); // Devuelve HTTP 200 OK con la lista de asignaciones en el cuerpo de la respuesta.
    }

    // @GetMapping("/{usuarioId}/{rolId}") expone GET /api/usuarios-roles/{usuarioId}/{rolId} para buscar una asignación por su clave compuesta.
    @GetMapping("/{usuarioId}/{rolId}")
    public ResponseEntity<Usuarios_RolesDTO> buscarPorId(@PathVariable Long usuarioId, @PathVariable Long rolId) { // Endpoint que busca una asignación por usuarioId y rolId recibidos en la URL.
        // @PathVariable Long usuarioId vincula el valor de {usuarioId} en la URL al primer parámetro del método.
        // @PathVariable Long rolId vincula el valor de {rolId} en la URL al segundo parámetro del método.
        Usuarios_RolesDTO asignacion = usuariosRolesService.buscarPorId(usuarioId, rolId); // Llama al servicio para buscar la asignación por su clave compuesta.
        return ResponseEntity.ok(asignacion); // Devuelve HTTP 200 OK con la asignación encontrada en el cuerpo.
    }

    // @GetMapping("/usuario/{usuarioId}") expone GET /api/usuarios-roles/usuario/{usuarioId} para listar los roles de un usuario.
    @GetMapping("/usuario/{usuarioId}")
    public ResponseEntity<List<Usuarios_RolesDTO>> listarPorUsuario(@PathVariable Long usuarioId) { // Endpoint que lista todos los roles asignados a un usuario específico.
        // @PathVariable Long usuarioId vincula el valor de {usuarioId} en la URL al parámetro usuarioId del método.
        List<Usuarios_RolesDTO> asignaciones = usuariosRolesService.listarPorUsuario(usuarioId); // Llama al servicio para obtener las asignaciones de ese usuario.
        return ResponseEntity.ok(asignaciones); // Devuelve HTTP 200 OK con la lista de asignaciones en el cuerpo.
    }

    // @GetMapping("/rol/{rolId}") expone GET /api/usuarios-roles/rol/{rolId} para listar los usuarios de un rol.
    @GetMapping("/rol/{rolId}")
    public ResponseEntity<List<Usuarios_RolesDTO>> listarPorRol(@PathVariable Long rolId) { // Endpoint que lista todos los usuarios que tienen asignado un rol específico.
        // @PathVariable Long rolId vincula el valor de {rolId} en la URL al parámetro rolId del método.
        List<Usuarios_RolesDTO> asignaciones = usuariosRolesService.listarPorRol(rolId); // Llama al servicio para obtener las asignaciones de ese rol.
        return ResponseEntity.ok(asignaciones); // Devuelve HTTP 200 OK con la lista de asignaciones en el cuerpo.
    }

    // @PostMapping expone POST /api/usuarios-roles para asignar un rol a un usuario.
    @PostMapping
    public ResponseEntity<Usuarios_RolesDTO> asignarRol(@Valid @RequestBody Usuarios_RolesDTO dto) { // Endpoint que crea la relación usuario-rol a partir del JSON recibido en el cuerpo.
        // @Valid valida que usuarioId y rolId no sean nulos (@NotNull) antes de ejecutar el método.
        // @RequestBody Usuarios_RolesDTO dto deserializa el JSON del cuerpo en un objeto Usuarios_RolesDTO con usuarioId y rolId.
        Usuarios_RolesDTO asignacionCreada = usuariosRolesService.asignarRol(dto.getUsuarioId(), dto.getRolId()); // Llama al servicio para crear la asignación aplicando validaciones de negocio.
        return ResponseEntity.status(org.springframework.http.HttpStatus.CREATED).body(asignacionCreada); // Devuelve HTTP 201 Created con la asignación creada en el cuerpo.
    }

    // @DeleteMapping("/{usuarioId}/{rolId}") expone DELETE /api/usuarios-roles/{usuarioId}/{rolId} para quitar un rol a un usuario.
    @DeleteMapping("/{usuarioId}/{rolId}")
    public ResponseEntity<Void> removerRol(@PathVariable Long usuarioId, @PathVariable Long rolId) { // Endpoint que elimina la relación usuario-rol por su clave compuesta.
        // @PathVariable Long usuarioId vincula el valor de {usuarioId} en la URL al primer parámetro del método.
        // @PathVariable Long rolId vincula el valor de {rolId} en la URL al segundo parámetro del método.
        usuariosRolesService.removerRol(usuarioId, rolId); // Llama al servicio para eliminar la asignación físicamente de la base de datos.
        return ResponseEntity.noContent().build(); // Devuelve HTTP 204 No Content indicando que la operación se realizó correctamente pero no hay cuerpo de respuesta.
    }
}
