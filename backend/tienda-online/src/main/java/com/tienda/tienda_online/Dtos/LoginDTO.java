package com.tienda.tienda_online.Dtos; // Paquete que agrupa los objetos de transferencia de datos (DTOs).

import jakarta.validation.constraints.Email; // Importa @Email para validar formato de correo electrónico.
import jakarta.validation.constraints.NotBlank; // Importa @NotBlank para validar que no esté vacío ni nulo.
import jakarta.validation.constraints.Size; // Importa @Size para validar longitud máxima.

/**
 * DTO para el inicio de sesión (login).
 * Transporta el correo electrónico y contraseña que el cliente envía al autenticarse.
 */
public class LoginDTO {

    @NotBlank(message = "El correo electrónico es obligatorio") // El correo no puede ser nulo, vacío ni solo espacios.
    @Email(message = "El correo electrónico no tiene un formato válido") // Debe tener formato de correo válido (usuario@dominio.com).
    @Size(max = 200, message = "El correo electrónico no puede exceder 200 caracteres") // Longitud máxima de 200 caracteres.
    private String email; // Correo electrónico del usuario que intenta iniciar sesión.

    @NotBlank(message = "La contraseña es obligatoria") // La contraseña no puede ser nula, vacía ni solo espacios.
    @Size(min = 8, max = 100, message = "La contraseña debe tener entre 8 y 100 caracteres") // Longitud entre 8 y 100 caracteres.
    private String password; // Contraseña en texto plano (se enviará por HTTPS).

    // Constructor vacío requerido por Jackson para deserializar el JSON entrante.
    public LoginDTO() {
    }

    // Constructor con parámetros para crear el DTO con valores iniciales.
    public LoginDTO(String email, String password) {
        this.email = email;
        this.password = password;
    }

    // Getter: devuelve el correo electrónico.
    public String getEmail() {
        return email;
    }

    // Setter: asigna el correo electrónico.
    public void setEmail(String email) {
        this.email = email;
    }

    // Getter: devuelve la contraseña.
    public String getPassword() {
        return password;
    }

    // Setter: asigna la contraseña.
    public void setPassword(String password) {
        this.password = password;
    }
}
