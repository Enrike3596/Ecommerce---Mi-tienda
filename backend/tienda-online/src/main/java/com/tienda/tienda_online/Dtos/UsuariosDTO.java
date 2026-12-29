package com.tienda.tienda_online.Dtos;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

/**
 * DTO de Usuarios.
 * Transporta los datos de un usuario entre cliente y backend sin exponer el hash de la contraseña.
 */
public class UsuariosDTO {

    // private = encapsulamiento: atributos accesibles solo dentro de esta clase mediante getters/setters.

    // ID autogenerado del usuario; puede ser null al crear.
    private Long id; // private: encapsulado.

    // Nombre completo del usuario.
    @NotBlank // @NotBlank = no puede ser null, vacío ni solo espacios.
    @Size(max = 150) // @Size = máximo 150 caracteres.
    private String nombre; // private: encapsulado.

    // Correo electrónico del usuario (único en la base de datos).
    @NotBlank // @NotBlank = obligatorio y con contenido real.
    @Email // @Email = debe tener formato válido de correo (usuario@dominio.com).
    @Size(max = 200) // @Size = máximo 200 caracteres.
    private String email; // private: encapsulado.

    // Contraseña en texto plano solo para la solicitud de registro/actualización.
    @NotBlank // @NotBlank = obligatoria al recibir la solicitud.
    @Size(min = 8, max = 100) // @Size = longitud mínima 8 y máxima 100 caracteres.
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY) // @JsonProperty(WRITE_ONLY) = Jackson la acepta al leer JSON de entrada, pero NUNCA la incluye al serializar respuestas.
    private String password; // private: encapsulado; el servicio la convertirá en hash antes de guardar.

    // true si el correo del usuario fue verificado.
    private Boolean verificado; // private: encapsulado (Boolean admite null; la entidad usa false).

    // true si la cuenta está activa.
    private Boolean activo; // private: encapsulado (la entidad usa true por defecto).

    // Fecha y hora de creación; la asigna la entidad con @PrePersist.
    private LocalDateTime creadoEn; // private: encapsulado.

    // Fecha y hora de última actualización; la asigna la entidad con @PreUpdate.
    private LocalDateTime actualizadoEn; // private: encapsulado.

    // Constructor vacío requerido por Jackson para convertir el JSON en objeto.
    public UsuariosDTO() {
    }

    // Getter: lee el id del usuario.
    public Long getId() {
        return id;
    }

    // Setter: asigna el id del usuario.
    public void setId(Long id) {
        this.id = id;
    }

    // Getter: devuelve el nombre del usuario.
    public String getNombre() {
        return nombre;
    }

    // Setter: asigna el nombre del usuario.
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

    // Getter: devuelve la contraseña recibida en la solicitud (no se serializa en respuestas).
    public String getPassword() {
        return password;
    }

    // Setter: asigna la contraseña recibida en la solicitud.
    public void setPassword(String password) {
        this.password = password;
    }

    // Getter: devuelve si el usuario está verificado.
    public Boolean getVerificado() {
        return verificado;
    }

    // Setter: asigna si el usuario está verificado.
    public void setVerificado(Boolean verificado) {
        this.verificado = verificado;
    }

    // Getter: devuelve si el usuario está activo.
    public Boolean getActivo() {
        return activo;
    }

    // Setter: asigna si el usuario está activo.
    public void setActivo(Boolean activo) {
        this.activo = activo;
    }

    // Getter: devuelve la fecha de creación.
    public LocalDateTime getCreadoEn() {
        return creadoEn;
    }

    // Setter: asigna la fecha de creación.
    public void setCreadoEn(LocalDateTime creadoEn) {
        this.creadoEn = creadoEn;
    }

    // Getter: devuelve la fecha de última actualización.
    public LocalDateTime getActualizadoEn() {
        return actualizadoEn;
    }

    // Setter: asigna la fecha de última actualización.
    public void setActualizadoEn(LocalDateTime actualizadoEn) {
        this.actualizadoEn = actualizadoEn;
    }
}
