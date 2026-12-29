package com.tienda.tienda_online.RestController; // Declara el paquete al que pertenece este controlador REST.

import com.tienda.tienda_online.Dtos.RolesDTO; // Importa el DTO que transporta los datos del rol entre cliente y backend.
import com.tienda.tienda_online.Service.RolesService; // Importa el servicio de lógica de negocio de roles.
import jakarta.validation.Valid; // Importa @Valid para validar los DTOs de entrada según las restricciones definidas.
import org.springframework.http.ResponseEntity; // Importa ResponseEntity para construir respuestas HTTP con código de estado y cuerpo.
import org.springframework.web.bind.annotation.*; // Importa todas las anotaciones de Spring MVC para endpoints REST.
import java.util.List; // Importa List para trabajar con colecciones de elementos en las respuestas.

@RestController // @RestController indica que esta clase expone endpoints REST y serializa los objetos devueltos a JSON automáticamente.
@RequestMapping("/api/roles") // @RequestMapping define la ruta base de este controlador: todas las rutas comenzarán con /api/roles.
public class RolesController {

    private final RolesService rolesService; // Atributo final que almacena la referencia al servicio de roles.

    // Constructor que recibe el servicio; Spring lo inyecta automáticamente al crear el controlador.
    public RolesController(RolesService rolesService) {
        this.rolesService = rolesService; // Asigna el servicio inyectado al atributo de la clase para usarlo en los endpoints.
    }

    // @GetMapping expone GET /api/roles para listar todos los roles registrados.
    @GetMapping
    public ResponseEntity<List<RolesDTO>> listarTodos() { // Endpoint que devuelve la lista completa de roles.
        List<RolesDTO> roles = rolesService.listarTodos(); // Llama al servicio para obtener todos los roles convertidos a DTO.
        return ResponseEntity.ok(roles); // Devuelve HTTP 200 OK con la lista de roles en el cuerpo de la respuesta.
    }

    // @GetMapping("/{id}") expone GET /api/roles/{id} para buscar un rol por su ID.
    @GetMapping("/{id}")
    public ResponseEntity<RolesDTO> buscarPorId(@PathVariable Long id) { // Endpoint que busca un rol por su ID recibido en la URL.
        // @PathVariable Long id vincula el valor de {id} en la URL al parámetro id del método.
        RolesDTO rol = rolesService.buscarPorId(id); // Llama al servicio para buscar el rol por ID.
        return ResponseEntity.ok(rol); // Devuelve HTTP 200 OK con el rol encontrado en el cuerpo.
    }

    // @GetMapping("/nombre") expone GET /api/roles/nombre?nombre=... para buscar un rol por su nombre.
    @GetMapping("/nombre")
    public ResponseEntity<RolesDTO> buscarPorNombre(@RequestParam String nombre) { // Endpoint que busca un rol por su nombre recibido como parámetro de consulta.
        // @RequestParam String nombre vincula el parámetro de consulta ?nombre=... al parámetro nombre del método.
        RolesDTO rol = rolesService.buscarPorNombre(nombre); // Llama al servicio para buscar el rol por nombre ignorando mayúsculas/minúsculas.
        return ResponseEntity.ok(rol); // Devuelve HTTP 200 OK con el rol encontrado en el cuerpo.
    }

    // @PostMapping expone POST /api/roles para crear un nuevo rol.
    @PostMapping
    public ResponseEntity<RolesDTO> crear(@Valid @RequestBody RolesDTO dto) { // Endpoint que crea un rol a partir del JSON recibido en el cuerpo de la solicitud.
        // @Valid valida el DTO de entrada (@NotBlank, @Size, etc.) antes de ejecutar el método.
        // @RequestBody RolesDTO dto deserializa el JSON del cuerpo de la petición en un objeto RolesDTO.
        RolesDTO rolCreado = rolesService.crear(dto); // Llama al servicio para crear el rol aplicando las validaciones de negocio.
        return ResponseEntity.status(org.springframework.http.HttpStatus.CREATED).body(rolCreado); // Devuelve HTTP 201 Created con el rol creado en el cuerpo.
    }

    // @PutMapping("/{id}") expone PUT /api/roles/{id} para actualizar un rol existente.
    @PutMapping("/{id}")
    public ResponseEntity<RolesDTO> actualizar(@PathVariable Long id, @Valid @RequestBody RolesDTO dto) { // Endpoint que actualiza un rol por su ID con los datos recibidos en el cuerpo.
        // @PathVariable Long id vincula el valor de {id} en la URL al parámetro id del método.
        // @Valid valida el DTO de entrada antes de procesar la actualización.
        // @RequestBody RolesDTO dto deserializa el JSON del cuerpo de la petición en un objeto RolesDTO con los nuevos datos.
        RolesDTO rolActualizado = rolesService.actualizar(id, dto); // Llama al servicio para actualizar el rol aplicando las validaciones de negocio.
        return ResponseEntity.ok(rolActualizado); // Devuelve HTTP 200 OK con el rol actualizado en el cuerpo.
    }

    // @DeleteMapping("/{id}") expone DELETE /api/roles/{id} para eliminar un rol por su ID.
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) { // Endpoint que elimina un rol de la base de datos por su ID.
        // @PathVariable Long id vincula el valor de {id} en la URL al parámetro id del método.
        rolesService.eliminar(id); // Llama al servicio para eliminar el rol físicamente de la base de datos.
        return ResponseEntity.noContent().build(); // Devuelve HTTP 204 No Content indicando que la operación se realizó correctamente pero no hay cuerpo de respuesta.
    }
}
