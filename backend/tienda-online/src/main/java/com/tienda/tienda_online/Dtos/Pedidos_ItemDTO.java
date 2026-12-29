package com.tienda.tienda_online.Dtos;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

/**
 * DTO de Pedidos_Item.
 * Representa una línea (producto comprado) dentro de un pedido.
 */
public class Pedidos_ItemDTO {

    // private = encapsulamiento: atributos accesibles solo dentro de esta clase mediante getters/setters.

    // ID autogenerado del ítem; puede ser null al crear.
    private Long id; // private: encapsulado.

    // ID del pedido al que pertenece este ítem (clave foránea pedido_id).
    @NotNull // @NotNull = obligatorio, no puede ser null.
    private Long pedidoId; // private: encapsulado.

    // ID del producto comprado (clave foránea producto_id).
    @NotBlank // @NotBlank = no puede ser null, vacío ni solo espacios.
    @Size(max = 100) // @Size = máximo 100 caracteres.
    private String productoId; // private: encapsulado.

    // ID de la variante de inventario comprada (talla + color); opcional.
    private Long inventarioId; // private: encapsulado; Long admite null.

    // Nombre del producto al momento de la compra (dato desnormalizado para historial).
    @NotBlank // @NotBlank = obligatorio.
    @Size(max = 200) // @Size = máximo 200 caracteres.
    private String nombreProducto; // private: encapsulado.

    // Talla comprada (por ejemplo "M").
    @NotBlank // @NotBlank = obligatoria.
    @Size(max = 20) // @Size = máximo 20 caracteres.
    private String talla; // private: encapsulado.

    // Color comprado (por ejemplo "Azul marea").
    @NotBlank // @NotBlank = obligatorio.
    @Size(max = 80) // @Size = máximo 80 caracteres.
    private String color; // private: encapsulado.

    // Precio unitario del producto al momento de la compra, en COP.
    @NotNull // @NotNull = obligatorio.
    @PositiveOrZero // @PositiveOrZero = debe ser mayor o igual a 0.
    private Long precioUnitario; // private: encapsulado.

    // Cantidad comprada del producto.
    @NotNull // @NotNull = obligatoria.
    @Min(1) // @Min = valor mínimo permitido; aquí al menos 1 unidad.
    private Integer cantidad; // private: encapsulado.

    // Subtotal del ítem (precioUnitario * cantidad), en COP.
    @NotNull // @NotNull = obligatorio.
    @PositiveOrZero // @PositiveOrZero = no puede ser negativo.
    private Long subtotalItem; // private: encapsulado.

    // Constructor vacío requerido por Jackson para convertir el JSON en objeto.
    public Pedidos_ItemDTO() {
    }

    // Getter: lee el id del ítem.
    public Long getId() {
        return id;
    }

    // Setter: asigna el id del ítem.
    public void setId(Long id) {
        this.id = id;
    }

    // Getter: devuelve el ID del pedido.
    public Long getPedidoId() {
        return pedidoId;
    }

    // Setter: asigna el ID del pedido.
    public void setPedidoId(Long pedidoId) {
        this.pedidoId = pedidoId;
    }

    // Getter: devuelve el ID del producto.
    public String getProductoId() {
        return productoId;
    }

    // Setter: asigna el ID del producto.
    public void setProductoId(String productoId) {
        this.productoId = productoId;
    }

    // Getter: devuelve el ID del inventario (puede ser null).
    public Long getInventarioId() {
        return inventarioId;
    }

    // Setter: asigna el ID del inventario.
    public void setInventarioId(Long inventarioId) {
        this.inventarioId = inventarioId;
    }

    // Getter: devuelve el nombre del producto.
    public String getNombreProducto() {
        return nombreProducto;
    }

    // Setter: asigna el nombre del producto.
    public void setNombreProducto(String nombreProducto) {
        this.nombreProducto = nombreProducto;
    }

    // Getter: devuelve la talla.
    public String getTalla() {
        return talla;
    }

    // Setter: asigna la talla.
    public void setTalla(String talla) {
        this.talla = talla;
    }

    // Getter: devuelve el color.
    public String getColor() {
        return color;
    }

    // Setter: asigna el color.
    public void setColor(String color) {
        this.color = color;
    }

    // Getter: devuelve el precio unitario.
    public Long getPrecioUnitario() {
        return precioUnitario;
    }

    // Setter: asigna el precio unitario.
    public void setPrecioUnitario(Long precioUnitario) {
        this.precioUnitario = precioUnitario;
    }

    // Getter: devuelve la cantidad.
    public Integer getCantidad() {
        return cantidad;
    }

    // Setter: asigna la cantidad.
    public void setCantidad(Integer cantidad) {
        this.cantidad = cantidad;
    }

    // Getter: devuelve el subtotal del ítem.
    public Long getSubtotalItem() {
        return subtotalItem;
    }

    // Setter: asigna el subtotal del ítem.
    public void setSubtotalItem(Long subtotalItem) {
        this.subtotalItem = subtotalItem;
    }
}
