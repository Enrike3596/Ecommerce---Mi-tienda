package com.tienda.tienda_online.Repository;

import com.tienda.tienda_online.Entity.Usuarios;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UsuariosRepository extends JpaRepository<Usuarios, Long> {

    Optional<Usuarios> findByEmailIgnoreCase(String email); // Busca un usuario por su correo electrónico sin distinguir mayúsculas ni minúsculas

    boolean existsByEmailIgnoreCase(String email); // Verifica si un correo ya está registrado antes de crear o actualizar un usuario

    List<Usuarios> findByActivoTrueOrderByNombreAsc(); // Lista los usuarios activos ordenados alfabéticamente para administración
}
