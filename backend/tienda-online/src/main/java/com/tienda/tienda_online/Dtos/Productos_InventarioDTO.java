package com.tienda.tienda_online.Dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

/**
 * DTO de Productos_Inventario.
 * Representa una variante de producto (producto + talla + color) con su stock disponible.
 */
public class Productos_InventarioDTO {

    // private = encapsulamiento: atributos accesibles solo dentro de esta clase mediante getters/setters.

    // ID autogenerado del registro de inventario; puede ser null al crear.
    private Long id; // private: encapsulado.

    // ID del producto (clave foránea producto_id).
    @NotBlank // @NotBlank = no puede ser null, vacío ni solo espacios.
    @Size(max = 100) // @Size = máximo 100 caracteres.
    private String productoId; // private: encapsulado.

    // ID de la talla (clave foránea talla_id).
    @NotNull // @NotNull = el valor no puede ser null (Long no admite texto).
    private Long tallaId; // private: encapsulado.

    // ID del color (clave foránea color_id).
    @NotNull // @NotNull = obligatorio, no puede ser null.
    private Long colorId; // private: encapsulado.

    // Cantidad de unidades disponibles en esta variante.
    @NotNull // @NotNull = debe enviarse la cantidad (aunque sea 0).
    @PositiveOrZero // @PositiveOrZero = no puede ser negativa; 0 sí es válido.
    private Integer stock; // private: encapsulado.

    // true si la variante está disponible para venta.
    private Boolean disponible; // private: encapsulado (Boolean admite null; la entidad usa true por defecto).

    // Constructor vacío requerido por Jackson para deserializar el JSON.
    public Productos_InventarioDTO() {
    }

    // Getter: lee el id del inventario.
    public Long getId() {
        return id;
    }

    // Setter: asigna el id del inventario.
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

    // Getter: devuelve el ID de la talla.
    public Long getTallaId() {
        return tallaId;
    }

    // Setter: asigna el ID de la talla.
    public void setTallaId(Long tallaId) {
        this.tallaId = tallaId;
    }

    // Getter: devuelve el ID del color.
    public Long getColorId() {
        return colorId;
    }

    // Setter: asigna el ID del color.
    public void setColorId(Long colorId) {
        this.colorId = colorId;
    }

    // Getter: devuelve el stock disponible.
    public Integer getStock() {
        return stock;
    }

    // Setter: asigna el stock disponible.
    public void setStock(Integer stock) {
        this.stock = stock;
    }

    // Getter: devuelve si la variante está disponible.
    public Boolean getDisponible() {
        return disponible;
    }

    // Setter: asigna si la variante está disponible.
    public void setDisponible(Boolean disponible) {
        this.disponible = disponible;
    }
}
