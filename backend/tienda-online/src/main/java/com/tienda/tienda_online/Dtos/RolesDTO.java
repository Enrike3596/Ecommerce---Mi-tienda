package com.tienda.tienda_online.Dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * DTO de Roles.
 * Transporta los datos de un rol de usuario (por ejemplo CLIENTE o ADMIN) entre cliente y backend.
 */
public class RolesDTO {

    // private = encapsulamiento: atributos accesibles solo dentro de esta clase mediante getters/setters.

    // ID autogenerado del rol; puede ser null al crear.
    private Long id; // private: encapsulado.

    // Nombre único del rol.
    @NotBlank // @NotBlank = no puede ser null, vacío ni solo espacios.
    @Size(max = 50) // @Size = máximo 50 caracteres.
    private String nombre; // private: encapsulado.

    // Descripción opcional del rol.
    @Size(max = 200) // @Size = máximo 200 caracteres (no es obligatoria).
    private String descripcion; // private: encapsulado.

    // Constructor vacío requerido por Jackson para deserializar el JSON.
    public RolesDTO() {
    }

    // Getter: lee el id del rol.
    public Long getId() {
        return id;
    }

    // Setter: asigna el id del rol.
    public void setId(Long id) {
        this.id = id;
    }

    // Getter: devuelve el nombre del rol.
    public String getNombre() {
        return nombre;
    }

    // Setter: asigna el nombre del rol.
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    // Getter: devuelve la descripción del rol.
    public String getDescripcion() {
        return descripcion;
    }

    // Setter: asigna la descripción del rol.
    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }
}
