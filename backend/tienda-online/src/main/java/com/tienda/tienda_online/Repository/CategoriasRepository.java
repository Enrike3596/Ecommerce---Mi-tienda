package com.tienda.tienda_online.Repository;

import com.tienda.tienda_online.Entity.Categorias;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoriasRepository extends JpaRepository<Categorias, String> {

    Optional<Categorias> findBySlug(String slug);

    boolean existsBySlug(String slug);

    List<Categorias> findByActivaTrueOrderByNombreAsc();
}
