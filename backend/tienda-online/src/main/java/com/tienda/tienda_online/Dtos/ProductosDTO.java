package com.tienda.tienda_online.Dtos;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO de Productos.
 * Transporta los datos de un producto entre el cliente (JSON) y el backend.
 * Las relaciones JPA se representan aquí como IDs (categoriaId) para no exponer entidades.
 */
public class ProductosDTO {

    // private = encapsulamiento: los atributos solo se leen/escriben mediante getters y setters.

    // ID del producto (por ejemplo "camiseta-costa").
    @NotBlank // @NotBlank = no puede ser null, vacío ni solo espacios.
    @Size(max = 100) // @Size = longitud máxima de 100 caracteres.
    private String id; // private: accesible solo dentro de esta clase.

    // ID de la categoría a la que pertenece el producto (clave foránea categoria_id).
    @NotBlank // @NotBlank = la categoría es obligatoria.
    @Size(max = 40) // @Size = máximo 40 caracteres.
    private String categoriaId; // private: encapsulado.

    // Nombre comercial del producto.
    @NotBlank // @NotBlank = obligatorio y con contenido.
    @Size(max = 200) // @Size = máximo 200 caracteres.
    private String nombre; // private: encapsulado.

    // Precio de venta en pesos colombianos (COP), número entero.
    @NotNull // @NotNull = no puede ser null (pero sí puede ser 0).
    @PositiveOrZero // @PositiveOrZero = debe ser un número mayor o igual a 0.
    private Long precio; // private: encapsulado.

    // Precio anterior tachado (opcional). Puede ser null si el producto no está en promoción.
    @PositiveOrZero // @PositiveOrZero = si viene, no puede ser negativo.
    private Long precioReferencia; // private: encapsulado.

    // Descripción detallada del producto.
    @NotBlank // @NotBlank = obligatoria.
    private String descripcion; // private: encapsulado (columna TEXT en la base de datos).

    // Material del producto (opcional).
    @Size(max = 200) // @Size = máximo 200 caracteres.
    private String material; // private: encapsulado.

    // Lista de características o detalles del producto (columna TEXT[] en PostgreSQL).
    // String[] = arreglo de textos; en JSON se representa como un arreglo ["dato1", "dato2"].
    private String[] detalles; // private: encapsulado.

    // Calificación promedio del producto entre 0.00 y 5.00.
    @DecimalMin("0.00") // @DecimalMin = valor decimal mínimo permitido (0.00).
    @DecimalMax("5.00") // @DecimalMax = valor decimal máximo permitido (5.00).
    private BigDecimal rating; // private: encapsulado; BigDecimal evita errores de redondeo.

    // Número total de reseñas del producto.
    @PositiveOrZero // @PositiveOrZero = no puede ser negativo.
    private Integer totalResenas; // private: encapsulado.

    // true si el producto es una novedad.
    private Boolean esNuevo; // private: encapsulado (Boolean admite null; si falta, la entidad usa false).

    // true si el producto aparece como destacado en la portada.
    private Boolean destacado; // private: encapsulado.

    // Etiqueta promocional opcional (por ejemplo "Best seller").
    @Size(max = 50) // @Size = máximo 50 caracteres.
    private String badge; // private: encapsulado.

    // true si el producto está activo y visible en la tienda.
    private Boolean activo; // private: encapsulado.

    // Fecha y hora de creación; la asigna la entidad con @PrePersist.
    private LocalDateTime creadoEn; // private: encapsulado.

    // Fecha y hora de última actualización; la asigna la entidad con @PreUpdate.
    private LocalDateTime actualizadoEn; // private: encapsulado.

    // Constructor vacío requerido por Jackson (JSON) y JPA para crear el objeto sin argumentos.
    public ProductosDTO() {
    }

    // Getter: permite leer el id desde fuera de la clase.
    public String getId() {
        return id;
    }

    // Setter: permite asignar el id desde fuera (por ejemplo al deserializar JSON).
    public void setId(String id) {
        this.id = id;
    }

    // Getter: devuelve el ID de la categoría.
    public String getCategoriaId() {
        return categoriaId;
    }

    // Setter: asigna el ID de la categoría.
    public void setCategoriaId(String categoriaId) {
        this.categoriaId = categoriaId;
    }

    // Getter: devuelve el nombre del producto.
    public String getNombre() {
        return nombre;
    }

    // Setter: asigna el nombre del producto.
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    // Getter: devuelve el precio del producto.
    public Long getPrecio() {
        return precio;
    }

    // Setter: asigna el precio del producto.
    public void setPrecio(Long precio) {
        this.precio = precio;
    }

    // Getter: devuelve el precio de referencia (tachado).
    public Long getPrecioReferencia() {
        return precioReferencia;
    }

    // Setter: asigna el precio de referencia.
    public void setPrecioReferencia(Long precioReferencia) {
        this.precioReferencia = precioReferencia;
    }

    // Getter: devuelve la descripción.
    public String getDescripcion() {
        return descripcion;
    }

    // Setter: asigna la descripción.
    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    // Getter: devuelve el material.
    public String getMaterial() {
        return material;
    }

    // Setter: asigna el material.
    public void setMaterial(String material) {
        this.material = material;
    }

    // Getter: devuelve el arreglo de detalles.
    public String[] getDetalles() {
        return detalles;
    }

    // Setter: asigna el arreglo de detalles.
    public void setDetalles(String[] detalles) {
        this.detalles = detalles;
    }

    // Getter: devuelve el rating del producto.
    public BigDecimal getRating() {
        return rating;
    }

    // Setter: asigna el rating del producto.
    public void setRating(BigDecimal rating) {
        this.rating = rating;
    }

    // Getter: devuelve el total de reseñas.
    public Integer getTotalResenas() {
        return totalResenas;
    }

    // Setter: asigna el total de reseñas.
    public void setTotalResenas(Integer totalResenas) {
        this.totalResenas = totalResenas;
    }

    // Getter: devuelve si el producto es nuevo.
    public Boolean getEsNuevo() {
        return esNuevo;
    }

    // Setter: asigna si el producto es nuevo.
    public void setEsNuevo(Boolean esNuevo) {
        this.esNuevo = esNuevo;
    }

    // Getter: devuelve si el producto es destacado.
    public Boolean getDestacado() {
        return destacado;
    }

    // Setter: asigna si el producto es destacado.
    public void setDestacado(Boolean destacado) {
        this.destacado = destacado;
    }

    // Getter: devuelve la etiqueta promocional.
    public String getBadge() {
        return badge;
    }

    // Setter: asigna la etiqueta promocional.
    public void setBadge(String badge) {
        this.badge = badge;
    }

    // Getter: devuelve si el producto está activo.
    public Boolean getActivo() {
        return activo;
    }

    // Setter: asigna si el producto está activo.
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
