package com.tienda.tienda_online.Dtos;

import jakarta.validation.constraints.NotNull;

/**
 * DTO de Usuarios_Roles.
 * Representa la asignación de un rol a un usuario (tabla intermedia usuario_roles).
 */
public class Usuarios_RolesDTO {

    // private = encapsulamiento: atributos accesibles solo dentro de esta clase mediante getters/setters.

    // ID del usuario al que se le asigna el rol (parte de la clave compuesta).
    @NotNull // @NotNull = el valor no puede ser null; es obligatorio enviar el usuario.
    private Long usuarioId; // private: encapsulado.

    // ID del rol que se asigna al usuario (parte de la clave compuesta).
    @NotNull // @NotNull = el valor no puede ser null; es obligatorio enviar el rol.
    private Long rolId; // private: encapsulado.

    // Constructor vacío requerido por Jackson para convertir el JSON en objeto.
    public Usuarios_RolesDTO() {
    }

    // Getter: lee el ID del usuario.
    public Long getUsuarioId() {
        return usuarioId;
    }

    // Setter: asigna el ID del usuario.
    public void setUsuarioId(Long usuarioId) {
        this.usuarioId = usuarioId;
    }

    // Getter: devuelve el ID del rol.
    public Long getRolId() {
        return rolId;
    }

    // Setter: asigna el ID del rol.
    public void setRolId(Long rolId) {
        this.rolId = rolId;
    }
}
