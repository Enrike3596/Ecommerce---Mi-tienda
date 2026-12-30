package com.tienda.tienda_online.Dtos; // Paquete que agrupa los objetos de transferencia de datos (DTOs).

/**
 * DTO de respuesta de autenticación.
 * Transporta el token JWT y datos básicos del usuario que se devuelven al cliente después de iniciar sesión.
 */
public class AuthResponseDTO {

    private String token; // Token JWT generado (ej. "eyJhbGciOiJIUzI1NiJ9...").
    private String tipo; // Tipo de token, siempre "Bearer" (estándar para JWT).
    private String email; // Correo electrónico del usuario autenticado.
    private String nombre; // Nombre del usuario autenticado.

    // Constructor vacío requerido por Jackson para serializar el objeto a JSON en la respuesta.
    public AuthResponseDTO() {
    }

    // Constructor con parámetros para crear la respuesta con todos los datos.
    public AuthResponseDTO(String token, String tipo, String email, String nombre) {
        this.token = token;
        this.tipo = tipo;
        this.email = email;
        this.nombre = nombre;
    }

    // Getter: devuelve el token JWT.
    public String getToken() {
        return token;
    }

    // Setter: asigna el token JWT.
    public void setToken(String token) {
        this.token = token;
    }

    // Getter: devuelve el tipo de token ("Bearer").
    public String getTipo() {
        return tipo;
    }

    // Setter: asigna el tipo de token.
    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    // Getter: devuelve el correo electrónico del usuario.
    public String getEmail() {
        return email;
    }

    // Setter: asigna el correo electrónico del usuario.
    public void setEmail(String email) {
        this.email = email;
    }

    // Getter: devuelve el nombre del usuario.
    public String getNombre() {
        return nombre;
    }

    // Setter: asigna el nombre del usuario.
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }
}
