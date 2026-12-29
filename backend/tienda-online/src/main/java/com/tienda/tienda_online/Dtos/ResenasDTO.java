package com.tienda.tienda_online.Dtos;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

/**
 * DTO de Resenas.
 * Transporta los datos de una reseña de producto entre cliente y backend.
 */
public class ResenasDTO {

    // private = encapsulamiento: atributos accesibles solo dentro de esta clase mediante getters/setters.

    // ID autogenerado de la reseña; puede ser null al crear.
    private Long id; // private: encapsulado.

    // ID del producto reseñado (clave foránea producto_id).
    @NotBlank // @NotBlank = no puede ser null, vacío ni solo espacios.
    @Size(max = 100) // @Size = máximo 100 caracteres.
    private String productoId; // private: encapsulado.

    // ID del usuario que escribió la reseña; opcional si es invitado o anónimo.
    private Long usuarioId; // private: encapsulado; Long admite null.

    // Nombre con el que se muestra la reseña.
    @NotBlank // @NotBlank = obligatorio.
    @Size(max = 150) // @Size = máximo 150 caracteres.
    private String nombre; // private: encapsulado.

    // Ciudad o ubicación del autor (opcional).
    @Size(max = 100) // @Size = máximo 100 caracteres.
    private String ubicacion; // private: encapsulado.

    // Calificación de la reseña entre 1 y 5.
    @NotNull // @NotNull = obligatoria, no puede ser null.
    @Min(1) // @Min = valor mínimo permitido: 1.
    @Max(5) // @Max = valor máximo permitido: 5.
    private Integer calificacion; // private: encapsulado.

    // Comentario de la reseña.
    @NotBlank // @NotBlank = obligatorio y con contenido.
    private String comentario; // private: encapsulado (columna TEXT).

    // true si la reseña fue verificada (compra confirmada).
    private Boolean verificada; // private: encapsulado (la entidad usa false por defecto).

    // Fecha y hora de creación; la asigna la entidad con @PrePersist.
    private LocalDateTime creadoEn; // private: encapsulado.

    // Constructor vacío requerido por Jackson para convertir el JSON en objeto.
    public ResenasDTO() {
    }

    // Getter: lee el id de la reseña.
    public Long getId() {
        return id;
    }

    // Setter: asigna el id de la reseña.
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

    // Getter: devuelve el ID del usuario (puede ser null).
    public Long getUsuarioId() {
        return usuarioId;
    }

    // Setter: asigna el ID del usuario.
    public void setUsuarioId(Long usuarioId) {
        this.usuarioId = usuarioId;
    }

    // Getter: devuelve el nombre del autor.
    public String getNombre() {
        return nombre;
    }

    // Setter: asigna el nombre del autor.
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    // Getter: devuelve la ubicación del autor.
    public String getUbicacion() {
        return ubicacion;
    }

    // Setter: asigna la ubicación del autor.
    public void setUbicacion(String ubicacion) {
        this.ubicacion = ubicacion;
    }

    // Getter: devuelve la calificación.
    public Integer getCalificacion() {
        return calificacion;
    }

    // Setter: asigna la calificación.
    public void setCalificacion(Integer calificacion) {
        this.calificacion = calificacion;
    }

    // Getter: devuelve el comentario.
    public String getComentario() {
        return comentario;
    }

    // Setter: asigna el comentario.
    public void setComentario(String comentario) {
        this.comentario = comentario;
    }

    // Getter: devuelve si la reseña está verificada.
    public Boolean getVerificada() {
        return verificada;
    }

    // Setter: asigna si la reseña está verificada.
    public void setVerificada(Boolean verificada) {
        this.verificada = verificada;
    }

    // Getter: devuelve la fecha de creación.
    public LocalDateTime getCreadoEn() {
        return creadoEn;
    }

    // Setter: asigna la fecha de creación.
    public void setCreadoEn(LocalDateTime creadoEn) {
        this.creadoEn = creadoEn;
    }
}
