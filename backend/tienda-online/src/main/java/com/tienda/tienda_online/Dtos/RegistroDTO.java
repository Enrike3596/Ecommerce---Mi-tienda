package com.tienda.tienda_online.Dtos; // Paquete que agrupa los objetos de transferencia de datos (DTOs).

import jakarta.validation.constraints.Email; // Importa @Email para validar formato de correo electrónico.
import jakarta.validation.constraints.NotBlank; // Importa @NotBlank para validar que no esté vacío ni nulo.
import jakarta.validation.constraints.Size; // Importa @Size para validar longitud.

/**
 * DTO para el registro de nuevos usuarios.
 * Transporta los datos necesarios para crear una cuenta de usuario en el sistema.
 */
public class RegistroDTO {

    @NotBlank(message = "El nombre es obligatorio") // El nombre no puede ser nulo, vacío ni solo espacios.
    @Size(max = 150, message = "El nombre no puede exceder 150 caracteres") // Longitud máxima de 150 caracteres.
    private String nombre; // Nombre completo del usuario.

    @NotBlank(message = "El correo electrónico es obligatorio") // El correo no puede ser nulo, vacío ni solo espacios.
    @Email(message = "El correo electrónico no tiene un formato válido") // Debe tener formato válido de correo.
    @Size(max = 200, message = "El correo electrónico no puede exceder 200 caracteres") // Longitud máxima de 200 caracteres.
    private String email; // Correo electrónico del nuevo usuario.

    @NotBlank(message = "La contraseña es obligatoria") // La contraseña no puede ser nula, vacía ni solo espacios.
    @Size(min = 8, max = 100, message = "La contraseña debe tener entre 8 y 100 caracteres") // Longitud entre 8 y 100 caracteres.
    private String password; // Contraseña en texto plano (se hasheará antes de guardar).

    // Constructor vacío requerido por Jackson para deserializar el JSON entrante.
    public RegistroDTO() {
    }

    // Constructor con parámetros.
    public RegistroDTO(String nombre, String email, String password) {
        this.nombre = nombre;
        this.email = email;
        this.password = password;
    }

    // Getter: devuelve el nombre.
    public String getNombre() {
        return nombre;
    }

    // Setter: asigna el nombre.
    public void setNombre(String nombre) {
        this.nombre = nombre;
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
