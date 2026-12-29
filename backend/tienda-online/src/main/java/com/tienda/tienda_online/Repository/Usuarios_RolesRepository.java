package com.tienda.tienda_online.Repository;

import com.tienda.tienda_online.Entity.Usuarios_Roles;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface Usuarios_RolesRepository extends JpaRepository<Usuarios_Roles, Usuarios_Roles.UsuarioRolId> {

    List<Usuarios_Roles> findByUsuarioId(Long usuarioId); // Lista las asignaciones de roles de un usuario para calcular sus permisos

    List<Usuarios_Roles> findByRolId(Long rolId); // Lista los usuarios que tienen asignado un rol específico

    boolean existsByUsuarioIdAndRolId(Long usuarioId, Long rolId); // Verifica si un usuario ya tiene asignado un rol determinado
}
