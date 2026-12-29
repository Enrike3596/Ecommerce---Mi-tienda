package com.tienda.tienda_online.Repository;

import com.tienda.tienda_online.Entity.Resenas;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ResenasRepository extends JpaRepository<Resenas, Long> {

    List<Resenas> findByProducto_IdOrderByCreadoEnDesc(String productoId); // Lista las reseñas de un producto de la más reciente a la más antigua

    List<Resenas> findByProducto_IdAndVerificadaTrueOrderByCreadoEnDesc(String productoId); // Lista solo las reseñas verificadas de un producto, de la más reciente a la más antigua

    long countByProducto_Id(Long productoId); // Cuenta el total de reseñas de un producto para actualizar total_resenas
}
