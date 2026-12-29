package com.tienda.tienda_online.Repository;

import com.tienda.tienda_online.Entity.Categorias;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoriasRepository extends JpaRepository<Categorias, String> {

    Optional<Categorias> findBySlug(String slug); // Busca una categoría por su slug único (usado en URLs amigables)

    boolean existsBySlug(String slug); // Verifica si ya existe una categoría con ese slug antes de crearla o actualizarla

    List<Categorias> findByActivaTrueOrderByNombreAsc(); // Lista las categorías activas ordenadas alfabéticamente para mostrarlas en el catálogo
}
