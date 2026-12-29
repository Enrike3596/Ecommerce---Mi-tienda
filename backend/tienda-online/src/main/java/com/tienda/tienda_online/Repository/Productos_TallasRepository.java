package com.tienda.tienda_online.Repository;

import com.tienda.tienda_online.Entity.Productos_Tallas;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface Productos_TallasRepository extends JpaRepository<Productos_Tallas, Long> {

    List<Productos_Tallas> findByProducto_IdOrderByOrdenAsc(String productoId); // Lista las tallas disponibles de un producto en el orden configurado

    Optional<Productos_Tallas> findByProducto_IdAndTallaIgnoreCase(String productoId, String talla); // Busca una talla específica de un producto sin distinguir mayúsculas ni minúsculas
}
