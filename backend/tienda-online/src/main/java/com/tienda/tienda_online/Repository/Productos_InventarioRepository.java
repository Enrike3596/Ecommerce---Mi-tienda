package com.tienda.tienda_online.Repository;

import com.tienda.tienda_online.Entity.Productos_Inventario;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface Productos_InventarioRepository extends JpaRepository<Productos_Inventario, Long> {

    Optional<Productos_Inventario> findByProducto_IdAndTalla_IdAndColor_Id(String productoId, Long tallaId, Long colorId); // Busca la variante exacta de un producto según talla y color para consultar su stock

    List<Productos_Inventario> findByProducto_IdAndDisponibleTrue(String productoId); // Lista las variantes disponibles de un producto para validar compras
}
