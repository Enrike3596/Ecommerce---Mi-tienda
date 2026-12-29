package com.tienda.tienda_online.Dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

/**
 * DTO de Productos_Imagenes.
 * Transporta los datos de una imagen de producto entre el cliente (JSON) y el backend.
 */
public class Productos_ImagenesDTO {

    // private = encapsulamiento: atributos accesibles solo dentro de la clase a través de getters/setters.

    // ID autogenerado de la imagen. Al no tener validación, puede venir null al crear.
    private Long id; // private: encapsulado; Long permite null.

    // ID del producto al que pertenece la imagen (clave foránea producto_id).
    @NotBlank // @NotBlank = no puede ser null, vacío ni solo espacios.
    @Size(max = 100) // @Size = máximo 100 caracteres.
    private String productoId; // private: encapsulado.

    // URL de la imagen.
    @NotBlank // @NotBlank = la URL es obligatoria.
    private String url; // private: encapsulado (columna TEXT).

    // Posición de la imagen dentro de la galería (0 = primera).
    @PositiveOrZero // @PositiveOrZero = debe ser mayor o igual a 0.
    private Integer orden; // private: encapsulado.

    // true si es la imagen principal que se muestra como portada.
    private Boolean esPrincipal; // private: encapsulado (Boolean admite null).

    // Constructor vacío: necesario para que Jackson convierta JSON a objeto.
    public Productos_ImagenesDTO() {
    }

    // Getter: lee el id de la imagen.
    public Long getId() {
        return id;
    }

    // Setter: asigna el id de la imagen.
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

    // Getter: devuelve la URL de la imagen.
    public String getUrl() {
        return url;
    }

    // Setter: asigna la URL de la imagen.
    public void setUrl(String url) {
        this.url = url;
    }

    // Getter: devuelve el orden de la imagen.
    public Integer getOrden() {
        return orden;
    }

    // Setter: asigna el orden de la imagen.
    public void setOrden(Integer orden) {
        this.orden = orden;
    }

    // Getter: devuelve si la imagen es principal.
    public Boolean getEsPrincipal() {
        return esPrincipal;
    }

    // Setter: asigna si la imagen es principal.
    public void setEsPrincipal(Boolean esPrincipal) {
        this.esPrincipal = esPrincipal;
    }
}
