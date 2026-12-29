package com.tienda.tienda_online.Entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(
        name = "producto_inventario",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_inventario_variante",
                columnNames = {"producto_id", "talla_id", "color_id"}
        )
)
public class Productos_Inventario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "producto_id", nullable = false)
    private Productos producto;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "talla_id", nullable = false)
    private Productos_Tallas talla;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "color_id", nullable = false)
    private Producto_Colores color;

    @Column(name = "stock", nullable = false)
    private Integer stock = 0;

    @Column(name = "disponible", nullable = false)
    private Boolean disponible = true;

    public Productos_Inventario() {
    }

    @PrePersist
    protected void onCreate() {
        if (stock == null) {
            stock = 0;
        }
        if (disponible == null) {
            disponible = true;
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Productos getProducto() {
        return producto;
    }

    public void setProducto(Productos producto) {
        this.producto = producto;
    }

    public Productos_Tallas getTalla() {
        return talla;
    }

    public void setTalla(Productos_Tallas talla) {
        this.talla = talla;
    }

    public Producto_Colores getColor() {
        return color;
    }

    public void setColor(Producto_Colores color) {
        this.color = color;
    }

    public Integer getStock() {
        return stock;
    }

    public void setStock(Integer stock) {
        this.stock = stock;
    }

    public Boolean getDisponible() {
        return disponible;
    }

    public void setDisponible(Boolean disponible) {
        this.disponible = disponible;
    }
}
