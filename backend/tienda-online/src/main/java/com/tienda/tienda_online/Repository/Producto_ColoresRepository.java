package com.tienda.tienda_online.Repository;

import com.tienda.tienda_online.Entity.Producto_Colores;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface Producto_ColoresRepository extends JpaRepository<Producto_Colores, Long> {

    List<Producto_Colores> findByProducto_IdOrderByOrdenAsc(String productoId); // Lista los colores disponibles de un producto ordenados para el selector
}
