package com.tienda.tienda_online.Entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "configuracion_negocio")
public class Configuracion_Negocio {

    @Id
    @Column(name = "id", nullable = false)
    private Integer id = 1;

    @Column(name = "descuento_porcentaje", nullable = false, precision = 5, scale = 2)
    private BigDecimal descuentoPorcentaje = new BigDecimal("10.00");

    @Column(name = "umbral_descuento", nullable = false)
    private Long umbralDescuento = 500000L;

    @Column(name = "costo_envio", nullable = false)
    private Long costoEnvio = 15000L;

    @Column(name = "cantidad_maxima_item", nullable = false)
    private Integer cantidadMaximaItem = 99;

    @Column(name = "actualizado_en", nullable = false)
    private LocalDateTime actualizadoEn;

    public Configuracion_Negocio() {
    }

    @PrePersist
    protected void onCreate() {
        if (id == null) {
            id = 1;
        }
        if (descuentoPorcentaje == null) {
            descuentoPorcentaje = new BigDecimal("10.00");
        }
        if (umbralDescuento == null) {
            umbralDescuento = 500000L;
        }
        if (costoEnvio == null) {
            costoEnvio = 15000L;
        }
        if (cantidadMaximaItem == null) {
            cantidadMaximaItem = 99;
        }
        if (actualizadoEn == null) {
            actualizadoEn = LocalDateTime.now();
        }
    }

    @PreUpdate
    protected void onUpdate() {
        actualizadoEn = LocalDateTime.now();
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public BigDecimal getDescuentoPorcentaje() {
        return descuentoPorcentaje;
    }

    public void setDescuentoPorcentaje(BigDecimal descuentoPorcentaje) {
        this.descuentoPorcentaje = descuentoPorcentaje;
    }

    public Long getUmbralDescuento() {
        return umbralDescuento;
    }

    public void setUmbralDescuento(Long umbralDescuento) {
        this.umbralDescuento = umbralDescuento;
    }

    public Long getCostoEnvio() {
        return costoEnvio;
    }

    public void setCostoEnvio(Long costoEnvio) {
        this.costoEnvio = costoEnvio;
    }

    public Integer getCantidadMaximaItem() {
        return cantidadMaximaItem;
    }

    public void setCantidadMaximaItem(Integer cantidadMaximaItem) {
        this.cantidadMaximaItem = cantidadMaximaItem;
    }

    public LocalDateTime getActualizadoEn() {
        return actualizadoEn;
    }

    public void setActualizadoEn(LocalDateTime actualizadoEn) {
        this.actualizadoEn = actualizadoEn;
    }
}
