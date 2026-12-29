package com.tienda.tienda_online.Dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

/**
 * DTO (Data Transfer Object) de Categorías.
 * Sirve para transportar los datos de una categoría entre el cliente (JSON) y el backend
 * sin exponer directamente la entidad JPA.
 */
public class CategoriasDTO {

    // private = encapsulamiento: el atributo solo es accesible dentro de esta clase.
    // Se lee y modifica mediante getters y setters; Jackson los usa para convertir el JSON.

    // Identificador de la categoría (por ejemplo "mujer", "hombre").
    @NotBlank // @NotBlank = el texto no puede ser null, vacío ("") ni solo espacios.
    @Size(max = 40) // @Size = limita la longitud del texto; aquí máximo 40 caracteres.
    private String id; // private: solo accesible dentro de esta clase.

    // Nombre visible de la categoría (por ejemplo "Mujer", "Hombre").
    @NotBlank // @NotBlank = el nombre es obligatorio y debe tener contenido real.
    @Size(max = 100) // @Size = máximo 100 caracteres, igual que la columna de la base de datos.
    private String nombre; // private: encapsulado dentro del DTO.

    // Slug para URLs amigables (por ejemplo "mujer", "accesorios").
    @NotBlank // @NotBlank = no puede faltar ni quedar vacío.
    @Size(max = 100) // @Size = máximo 100 caracteres.
    private String slug; // private: encapsulado.

    // Indica si la categoría está activa y visible en el catálogo.
    // Boolean (objeto) puede ser null; si no se envía, la entidad aplica el valor por defecto true.
    private Boolean activa; // private: encapsulado.

    // Fecha y hora de creación; normalmente la asigna la entidad con @PrePersist.
    // LocalDateTime = fecha y hora sin zona horaria; en JSON viaja como texto ISO.
    private LocalDateTime creadoEn; // private: encapsulado.

    // Fecha y hora de la última actualización; la actualiza la entidad con @PreUpdate.
    private LocalDateTime actualizadoEn; // private: encapsulado.

    // Constructor vacío: lo usan Jackson (para convertir JSON a objeto) y JPA para instanciar sin argumentos.
    public CategoriasDTO() {
    }

    // Getter: permite LEER el atributo privado id desde fuera de la clase.
    public String getId() {
        return id;
    }

    // Setter: permite ASIGNAR un valor al atributo privado id desde fuera (Jackson lo usa al recibir JSON).
    public void setId(String id) {
        this.id = id;
    }

    // Getter: devuelve el nombre de la categoría.
    public String getNombre() {
        return nombre;
    }

    // Setter: asigna el nombre de la categoría.
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    // Getter: devuelve el slug de la categoría.
    public String getSlug() {
        return slug;
    }

    // Setter: asigna el slug de la categoría.
    public void setSlug(String slug) {
        this.slug = slug;
    }

    // Getter: devuelve si la categoría está activa.
    public Boolean getActiva() {
        return activa;
    }

    // Setter: asigna el estado activo/inactivo de la categoría.
    public void setActiva(Boolean activa) {
        this.activa = activa;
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
