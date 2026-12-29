package com.tienda.tienda_online.Dtos;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO de Configuracion_Negocio.
 * Transporta las reglas comerciales configurables (descuento, umbral, envío y cantidad máxima).
 */
public class Configuracion_NegocioDTO {

    // private = encapsulamiento: atributos accesibles solo dentro de esta clase mediante getters/setters.

    // ID de la configuración; siempre debe ser 1 porque solo existe un registro (singleton).
    @Min(1) // @Min = valor mínimo permitido: 1.
    @Max(1) // @Max = valor máximo permitido: 1 (así se garantiza el singleton).
    private Integer id; // private: encapsulado.

    // Porcentaje de descuento aplicable (por ejemplo 10.00 = 10 %).
    @NotNull // @NotNull = obligatorio, no puede ser null.
    @DecimalMin("0.00") // @DecimalMin = valor decimal mínimo permitido: 0.00.
    @DecimalMax("100.00") // @DecimalMax = valor decimal máximo permitido: 100.00.
    private BigDecimal descuentoPorcentaje; // private: encapsulado; BigDecimal evita errores de precisión.

    // Monto mínimo de compra en COP para aplicar el descuento.
    @NotNull // @NotNull = obligatorio.
    @PositiveOrZero // @PositiveOrZero = debe ser mayor o igual a 0.
    private Long umbralDescuento; // private: encapsulado.

    // Costo de envío en COP cuando no se supera el umbral.
    @NotNull // @NotNull = obligatorio.
    @PositiveOrZero // @PositiveOrZero = no puede ser negativo.
    private Long costoEnvio; // private: encapsulado.

    // Cantidad máxima de unidades permitidas por ítem en el carrito.
    @NotNull // @NotNull = obligatorio.
    @Min(1) // @Min = debe ser al menos 1.
    private Integer cantidadMaximaItem; // private: encapsulado.

    // Fecha y hora de la última actualización; la asigna la entidad con @PrePersist/@PreUpdate.
    private LocalDateTime actualizadoEn; // private: encapsulado.

    // Constructor vacío requerido por Jackson para deserializar el JSON.
    public Configuracion_NegocioDTO() {
    }

    // Getter: lee el id de la configuración.
    public Integer getId() {
        return id;
    }

    // Setter: asigna el id de la configuración.
    public void setId(Integer id) {
        this.id = id;
    }

    // Getter: devuelve el porcentaje de descuento.
    public BigDecimal getDescuentoPorcentaje() {
        return descuentoPorcentaje;
    }

    // Setter: asigna el porcentaje de descuento.
    public void setDescuentoPorcentaje(BigDecimal descuentoPorcentaje) {
        this.descuentoPorcentaje = descuentoPorcentaje;
    }

    // Getter: devuelve el umbral de descuento.
    public Long getUmbralDescuento() {
        return umbralDescuento;
    }

    // Setter: asigna el umbral de descuento.
    public void setUmbralDescuento(Long umbralDescuento) {
        this.umbralDescuento = umbralDescuento;
    }

    // Getter: devuelve el costo de envío.
    public Long getCostoEnvio() {
        return costoEnvio;
    }

    // Setter: asigna el costo de envío.
    public void setCostoEnvio(Long costoEnvio) {
        this.costoEnvio = costoEnvio;
    }

    // Getter: devuelve la cantidad máxima por ítem.
    public Integer getCantidadMaximaItem() {
        return cantidadMaximaItem;
    }

    // Setter: asigna la cantidad máxima por ítem.
    public void setCantidadMaximaItem(Integer cantidadMaximaItem) {
        this.cantidadMaximaItem = cantidadMaximaItem;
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
