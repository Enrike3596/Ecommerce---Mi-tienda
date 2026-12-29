package com.tienda.tienda_online.Dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

/**
 * DTO de Producto_Colores.
 * Transporta los datos de un color disponible de un producto entre el cliente y el backend.
 */
public class Producto_ColoresDTO {

    // private = encapsulamiento: los atributos solo se acceden desde esta clase mediante getters/setters.

    // ID autogenerado del color; puede ser null cuando se va a crear.
    private Long id; // private: encapsulado.

    // ID del producto al que pertenece el color (clave foránea producto_id).
    @NotBlank // @NotBlank = obligatorio, no null ni vacío ni solo espacios.
    @Size(max = 100) // @Size = máximo 100 caracteres.
    private String productoId; // private: encapsulado.

    // Nombre del color (por ejemplo "Blanco", "Azul marea").
    @NotBlank // @NotBlank = obligatorio.
    @Size(max = 80) // @Size = máximo 80 caracteres.
    private String nombre; // private: encapsulado.

    // Código hexadecimal del color (por ejemplo "#f4f1ea").
    @NotBlank // @NotBlank = obligatorio.
    @Pattern(regexp = "^#[0-9A-Fa-f]{6}$") // @Pattern = debe cumplir la expresión regular: # seguido de exactamente 6 dígitos hexadecimales.
    private String codigoHex; // private: encapsulado.

    // Orden en el que se muestra el color en el selector.
    @PositiveOrZero // @PositiveOrZero = debe ser mayor o igual a 0.
    private Integer orden; // private: encapsulado.

    // Constructor vacío requerido por Jackson para deserializar el JSON.
    public Producto_ColoresDTO() {
    }

    // Getter: lee el id del color.
    public Long getId() {
        return id;
    }

    // Setter: asigna el id del color.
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

    // Getter: devuelve el nombre del color.
    public String getNombre() {
        return nombre;
    }

    // Setter: asigna el nombre del color.
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    // Getter: devuelve el código hexadecimal.
    public String getCodigoHex() {
        return codigoHex;
    }

    // Setter: asigna el código hexadecimal.
    public void setCodigoHex(String codigoHex) {
        this.codigoHex = codigoHex;
    }

    // Getter: devuelve el orden del color.
    public Integer getOrden() {
        return orden;
    }

    // Setter: asigna el orden del color.
    public void setOrden(Integer orden) {
        this.orden = orden;
    }
}
