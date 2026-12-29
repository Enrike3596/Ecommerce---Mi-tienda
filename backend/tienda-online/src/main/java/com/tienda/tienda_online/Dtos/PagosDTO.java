package com.tienda.tienda_online.Dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

/**
 * DTO de Pagos.
 * Transporta los datos del pago asociado a un pedido (sin datos sensibles de tarjeta).
 */
public class PagosDTO {

    // private = encapsulamiento: atributos accesibles solo dentro de esta clase mediante getters/setters.

    // ID autogenerado del pago; puede ser null al crear.
    private Long id; // private: encapsulado.

    // ID del pedido al que corresponde el pago (relación uno a uno).
    @NotNull // @NotNull = obligatorio, no puede ser null.
    private Long pedidoId; // private: encapsulado.

    // Referencia del proveedor de pagos (opcional).
    @Size(max = 150) // @Size = máximo 150 caracteres.
    private String referenciaExterna; // private: encapsulado.

    // Método de pago utilizado.
    @NotBlank // @NotBlank = no puede ser null, vacío ni solo espacios.
    @Size(max = 50) // @Size = máximo 50 caracteres.
    private String metodo; // private: encapsulado.

    // Monto pagado en pesos colombianos (COP).
    @NotNull // @NotNull = obligatorio.
    @PositiveOrZero // @PositiveOrZero = debe ser mayor o igual a 0.
    private Long monto; // private: encapsulado.

    // Estado del pago (por ejemplo PENDIENTE, APROBADO, RECHAZADO).
    @NotBlank // @NotBlank = obligatorio.
    @Size(max = 40) // @Size = máximo 40 caracteres.
    private String estado; // private: encapsulado.

    // Fecha y hora de creación; la asigna la entidad con @PrePersist.
    private LocalDateTime creadoEn; // private: encapsulado.

    // Fecha y hora de última actualización; la asigna la entidad con @PreUpdate.
    private LocalDateTime actualizadoEn; // private: encapsulado.

    // Constructor vacío requerido por Jackson para deserializar el JSON.
    public PagosDTO() {
    }

    // Getter: lee el id del pago.
    public Long getId() {
        return id;
    }

    // Setter: asigna el id del pago.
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

    // Getter: devuelve la referencia externa.
    public String getReferenciaExterna() {
        return referenciaExterna;
    }

    // Setter: asigna la referencia externa.
    public void setReferenciaExterna(String referenciaExterna) {
        this.referenciaExterna = referenciaExterna;
    }

    // Getter: devuelve el método de pago.
    public String getMetodo() {
        return metodo;
    }

    // Setter: asigna el método de pago.
    public void setMetodo(String metodo) {
        this.metodo = metodo;
    }

    // Getter: devuelve el monto del pago.
    public Long getMonto() {
        return monto;
    }

    // Setter: asigna el monto del pago.
    public void setMonto(Long monto) {
        this.monto = monto;
    }

    // Getter: devuelve el estado del pago.
    public String getEstado() {
        return estado;
    }

    // Setter: asigna el estado del pago.
    public void setEstado(String estado) {
        this.estado = estado;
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
