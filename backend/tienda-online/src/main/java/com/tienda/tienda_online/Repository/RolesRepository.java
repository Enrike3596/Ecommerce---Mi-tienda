package com.tienda.tienda_online.Repository;

import com.tienda.tienda_online.Entity.Roles;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RolesRepository extends JpaRepository<Roles, Long> {

    Optional<Roles> findByNombreIgnoreCase(String nombre); // Busca un rol por su nombre sin distinguir mayúsculas ni minúsculas (por ejemplo, ADMIN o CLIENTE)

    boolean existsByNombreIgnoreCase(String nombre); // Verifica si un rol ya existe para evitar nombres duplicados
}
