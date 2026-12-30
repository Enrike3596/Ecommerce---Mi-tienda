package com.tienda.tienda_online.RestController; // Paquete de los controladores REST de la aplicacion.

import com.tienda.tienda_online.Dtos.AuthResponseDTO; // DTO con la respuesta de autenticacion (token, tipo, email, nombre).
import com.tienda.tienda_online.Dtos.LoginDTO; // DTO con credenciales de inicio de sesion (email y password).
import com.tienda.tienda_online.Dtos.RegistroDTO; // DTO con datos para registrar un nuevo usuario.
import com.tienda.tienda_online.service.AuthService; // Servicio que contiene la logica de autenticacion.
import jakarta.validation.Valid; // Valida los DTOs de entrada antes de ejecutar el metodo.
import org.springframework.http.HttpStatus; // Importa codigos de estado HTTP (OK, CREATED, BAD_REQUEST, etc.).
import org.springframework.http.ResponseEntity; // Construye respuestas HTTP con codigo de estado y cuerpo.
import org.springframework.web.bind.annotation.*; // Anotaciones de Spring MVC para endpoints REST (@RestController, @PostMapping, etc.).

/**
 * Controlador de autenticacion.
 * Expone endpoints publicos para iniciar sesion (login) y registrar nuevos usuarios.
 * No requiere autenticacion previa (configurado como permitAll en SecurityConfig).
 */
@RestController // Indica que esta clase expone endpoints REST y serializa respuestas a JSON automaticamente.
@RequestMapping("/api/auth") // Ruta base: todas las rutas de este controlador comienzan con /api/auth.
public class AuthController {

    private final AuthService authService; // Servicio que contiene la logica de autenticacion (login y registro).

    // Constructor: Spring inyecta automaticamente el servicio de autenticacion.
    public AuthController(AuthService authService) {
        this.authService = authService; // Guarda el servicio para usarlo en los endpoints.
    }

    /**
     * Endpoint de inicio de sesion.
     * Recibe el correo electronico y contraseña del cliente, valida las credenciales
     * y devuelve un token JWT si son correctas.
     *
     * URL: POST /api/auth/login
     * Cuerpo: { "email": "usuario@correo.com", "password": "contraseña123" }
     *
     * @param dto DTO con correo electronico y contraseña (validado con @Valid).
     * @return ResponseEntity con HTTP 200 OK y el token JWT si es exitoso,
     *         o HTTP 400 Bad Request si hay error de validacion o credenciales invalidas.
     */
    @PostMapping("/login") // Mapea HTTP POST /api/auth/login a este metodo.
    public ResponseEntity<AuthResponseDTO> login(@Valid @RequestBody LoginDTO dto) {
        // @Valid valida que el email tenga formato correcto y la contrasenia tenga entre 8 y 100 caracteres.
        // @RequestBody deserializa el JSON del cuerpo de la peticion en un objeto LoginDTO.
        try {
            AuthResponseDTO respuesta = authService.login(dto); // Llama al servicio para autenticar y generar el token.
            return ResponseEntity.ok(respuesta); // Devuelve HTTP 200 OK con la respuesta que contiene el token.
        } catch (RuntimeException e) {
            // Si el servicio lanza una excepcion (credenciales invalidas), devuelve HTTP 400 Bad Request.
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Endpoint de registro de nuevo usuario.
     * Crea una nueva cuenta de usuario, hashea la contrasenia y devuelve un token JWT.
     *
     * URL: POST /api/auth/register
     * Cuerpo: { "nombre": "Juan Perez", "email": "juan@correo.com", "password": "contraseña123" }
     *
     * @param dto DTO con nombre, correo electronico y contrasenia (validado con @Valid).
     * @return ResponseEntity con HTTP 201 Created y el token JWT si es exitoso,
     *         o HTTP 400 Bad Request si el correo ya existe o hay error de validacion.
     */
    @PostMapping("/register") // Mapea HTTP POST /api/auth/register a este metodo.
    public ResponseEntity<AuthResponseDTO> registrar(@Valid @RequestBody RegistroDTO dto) {
        // @Valid valida que nombre, email y contrasenia cumplan las restricciones definidas en RegistroDTO.
        // @RequestBody deserializa el JSON del cuerpo de la peticion en un objeto RegistroDTO.
        try {
            AuthResponseDTO respuesta = authService.registrar(dto); // Llama al servicio para registrar y generar el token.
            return ResponseEntity.status(HttpStatus.CREATED).body(respuesta); // Devuelve HTTP 201 Created.
        } catch (RuntimeException e) {
            // Si el servicio lanza una excepcion (correo duplicado), devuelve HTTP 400 Bad Request.
            return ResponseEntity.badRequest().build();
        }
    }
}
