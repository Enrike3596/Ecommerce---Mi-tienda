package com.tienda.tienda_online.Repository;

import com.tienda.tienda_online.Entity.Productos;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductosRepository extends JpaRepository<Productos, String> {

    List<Productos> findByActivoTrueOrderByNombreAsc(); // Lista todos los productos activos ordenados alfabéticamente

    List<Productos> findByCategoria_IdAndActivoTrue(String categoriaId); // Lista los productos activos que pertenecen a una categoría específica

    List<Productos> findByDestacadoTrueAndActivoTrue(); // Lista los productos activos marcados como destacados para la portada

    List<Productos> findByEsNuevoTrueAndActivoTrue(); // Lista los productos activos marcados como novedades

    boolean existsByCategoria_Id(String categoriaId); // Verifica si una categoría tiene productos asociados antes de eliminarla
}
