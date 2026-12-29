package com.tienda.tienda_online.Dtos;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

/**
 * DTO de Pedidos.
 * Transporta los datos de un pedido entre cliente y backend, incluyendo datos del comprador y totales.
 */
public class PedidosDTO {

    // private = encapsulamiento: atributos accesibles solo dentro de esta clase mediante getters/setters.

    // ID autogenerado del pedido; puede ser null al crear.
    private Long id; // private: encapsulado.

    // Referencia única del pedido (por ejemplo "MAR-XXXXXX").
    @NotBlank // @NotBlank = no puede ser null, vacío ni solo espacios.
    @Size(max = 50) // @Size = máximo 50 caracteres.
    private String referencia; // private: encapsulado.

    // ID del usuario que hizo el pedido; es opcional porque un invitado puede comprar sin cuenta.
    private Long usuarioId; // private: encapsulado; Long admite null.

    // Nombre del cliente que recibe el pedido.
    @NotBlank // @NotBlank = obligatorio.
    @Size(max = 150) // @Size = máximo 150 caracteres.
    private String nombreCliente; // private: encapsulado.

    // Correo electrónico de contacto del cliente.
    @NotBlank // @NotBlank = obligatorio.
    @Email // @Email = debe tener formato válido de correo electrónico.
    @Size(max = 200) // @Size = máximo 200 caracteres.
    private String email; // private: encapsulado.

    // Teléfono de contacto del cliente.
    @NotBlank // @NotBlank = obligatorio.
    @Size(max = 50) // @Size = máximo 50 caracteres.
    private String telefono; // private: encapsulado.

    // Dirección de entrega del pedido.
    @NotBlank // @NotBlank = obligatoria.
    private String direccion; // private: encapsulado (columna TEXT).

    // Método de pago elegido (por ejemplo "efectivo", "transferencia", "contraentrega").
    @NotBlank // @NotBlank = obligatorio.
    @Size(max = 50) // @Size = máximo 50 caracteres.
    private String metodoPago; // private: encapsulado.

    // Subtotal del pedido en pesos colombianos (COP), sin descuentos ni envío.
    @NotNull // @NotNull = debe enviarse; no puede ser null.
    @PositiveOrZero // @PositiveOrZero = debe ser mayor o igual a 0.
    private Long subtotal; // private: encapsulado.

    // Descuento aplicado en COP; opcional, por defecto 0.
    @PositiveOrZero // @PositiveOrZero = si viene, no puede ser negativo.
    private Long descuento; // private: encapsulado.

    // Costo de envío en COP; opcional, por defecto 0.
    @PositiveOrZero // @PositiveOrZero = si viene, no puede ser negativo.
    private Long envio; // private: encapsulado.

    // Total final del pedido en COP.
    @NotNull // @NotNull = obligatorio.
    @PositiveOrZero // @PositiveOrZero = no puede ser negativo.
    private Long total; // private: encapsulado.

    // Estado del pedido (por ejemplo PENDIENTE, ENVIADO, ENTREGADO); por defecto PENDIENTE.
    @Size(max = 40) // @Size = máximo 40 caracteres.
    private String estado; // private: encapsulado.

    // Fecha y hora de creación; la asigna la entidad con @PrePersist.
    private LocalDateTime creadoEn; // private: encapsulado.

    // Constructor vacío requerido por Jackson para deserializar el JSON.
    public PedidosDTO() {
    }

    // Getter: lee el id del pedido.
    public Long getId() {
        return id;
    }

    // Setter: asigna el id del pedido.
    public void setId(Long id) {
        this.id = id;
    }

    // Getter: devuelve la referencia del pedido.
    public String getReferencia() {
        return referencia;
    }

    // Setter: asigna la referencia del pedido.
    public void setReferencia(String referencia) {
        this.referencia = referencia;
    }

    // Getter: devuelve el ID del usuario (puede ser null si es invitado).
    public Long getUsuarioId() {
        return usuarioId;
    }

    // Setter: asigna el ID del usuario.
    public void setUsuarioId(Long usuarioId) {
        this.usuarioId = usuarioId;
    }

    // Getter: devuelve el nombre del cliente.
    public String getNombreCliente() {
        return nombreCliente;
    }

    // Setter: asigna el nombre del cliente.
    public void setNombreCliente(String nombreCliente) {
        this.nombreCliente = nombreCliente;
    }

    // Getter: devuelve el correo electrónico del cliente.
    public String getEmail() {
        return email;
    }

    // Setter: asigna el correo electrónico del cliente.
    public void setEmail(String email) {
        this.email = email;
    }

    // Getter: devuelve el teléfono del cliente.
    public String getTelefono() {
        return telefono;
    }

    // Setter: asigna el teléfono del cliente.
    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    // Getter: devuelve la dirección de entrega.
    public String getDireccion() {
        return direccion;
    }

    // Setter: asigna la dirección de entrega.
    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    // Getter: devuelve el método de pago.
    public String getMetodoPago() {
        return metodoPago;
    }

    // Setter: asigna el método de pago.
    public void setMetodoPago(String metodoPago) {
        this.metodoPago = metodoPago;
    }

    // Getter: devuelve el subtotal.
    public Long getSubtotal() {
        return subtotal;
    }

    // Setter: asigna el subtotal.
    public void setSubtotal(Long subtotal) {
        this.subtotal = subtotal;
    }

    // Getter: devuelve el descuento.
    public Long getDescuento() {
        return descuento;
    }

    // Setter: asigna el descuento.
    public void setDescuento(Long descuento) {
        this.descuento = descuento;
    }

    // Getter: devuelve el costo de envío.
    public Long getEnvio() {
        return envio;
    }

    // Setter: asigna el costo de envío.
    public void setEnvio(Long envio) {
        this.envio = envio;
    }

    // Getter: devuelve el total del pedido.
    public Long getTotal() {
        return total;
    }

    // Setter: asigna el total del pedido.
    public void setTotal(Long total) {
        this.total = total;
    }

    // Getter: devuelve el estado del pedido.
    public String getEstado() {
        return estado;
    }

    // Setter: asigna el estado del pedido.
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
}
