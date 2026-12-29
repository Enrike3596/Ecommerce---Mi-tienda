package com.tienda.tienda_online.Dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

/**
 * DTO de Productos_Tallas.
 * Transporta los datos de una talla disponible de un producto entre el cliente y el backend.
 */
public class Productos_TallasDTO {

    // private = encapsulamiento: atributos accesibles solo dentro de la clase mediante getters/setters.

    // ID autogenerado de la talla; puede ser null al crear.
    private Long id; // private: encapsulado.

    // ID del producto al que pertenece la talla (clave foránea producto_id).
    @NotBlank // @NotBlank = no puede ser null, vacío ni solo espacios.
    @Size(max = 100) // @Size = máximo 100 caracteres.
    private String productoId; // private: encapsulado.

    // Valor de la talla (por ejemplo "S", "M", "38", "Única").
    @NotBlank // @NotBlank = obligatoria.
    @Size(max = 20) // @Size = máximo 20 caracteres.
    private String talla; // private: encapsulado.

    // Orden de visualización de la talla.
    @PositiveOrZero // @PositiveOrZero = debe ser mayor o igual a 0.
    private Integer orden; // private: encapsulado.

    // Constructor vacío requerido por Jackson para convertir el JSON en objeto.
    public Productos_TallasDTO() {
    }

    // Getter: lee el id de la talla.
    public Long getId() {
        return id;
    }

    // Setter: asigna el id de la talla.
    public void setId(Long id) {
        this.id = id;
    }

    // Getter: devuelve el ID del producto.
    public String getProductoId() {
        return productoId;
    }

    // Setter: asigna el ID del producto.
    public void setProductoId(String productoId) {
        this.productoId = productoId;
    }

    // Getter: devuelve el valor de la talla.
    public String getTalla() {
        return talla;
    }

    // Setter: asigna el valor de la talla.
    public void setTalla(String talla) {
        this.talla = talla;
    }

    // Getter: devuelve el orden de la talla.
    public Integer getOrden() {
        return orden;
    }

    // Setter: asigna el orden de la talla.
    public void setOrden(Integer orden) {
        this.orden = orden;
    }
}
