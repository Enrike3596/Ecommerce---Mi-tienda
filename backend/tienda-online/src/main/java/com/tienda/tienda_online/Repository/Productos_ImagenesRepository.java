package com.tienda.tienda_online.Repository;

import com.tienda.tienda_online.Entity.Productos_Imagenes;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface Productos_ImagenesRepository extends JpaRepository<Productos_Imagenes, Long> {

    List<Productos_Imagenes> findByProducto_IdOrderByOrdenAsc(String productoId); // Lista las imágenes de un producto respetando el orden de visualización

    Optional<Productos_Imagenes> findFirstByProducto_IdAndEsPrincipalTrueOrderByOrdenAsc(String productoId); // Obtiene la imagen principal de un producto para mostrarla como portada
}
