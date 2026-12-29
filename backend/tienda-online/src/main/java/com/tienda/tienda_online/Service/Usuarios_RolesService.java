package com.tienda.tienda_online.Service; // Declara el paquete al que pertenece esta clase.

import com.tienda.tienda_online.Dtos.Usuarios_RolesDTO; // Importa el DTO que transporta la relación usuario-rol.
import com.tienda.tienda_online.Entity.Usuarios_Roles; // Importa la entidad JPA de la tabla intermedia usuario-rol.
import com.tienda.tienda_online.Repository.Usuarios_RolesRepository; // Importa el repositorio de Spring Data JPA para la tabla usuario-rol.
import org.springframework.stereotype.Service; // Importa @Service para marcar esta clase como componente de lógica de negocio.
import org.springframework.transaction.annotation.Transactional; // Importa @Transactional para gestionar transacciones de base de datos.
import java.util.List; // Importa List para trabajar con colecciones.
import java.util.stream.Collectors; // Importa Collectors para transformar colecciones.

@Service // @Service indica a Spring que esta clase es un bean de servicio gestionado por el contenedor.
public class Usuarios_RolesService {

    private final Usuarios_RolesRepository usuariosRolesRepository; // Atributo final con la referencia al repositorio usuario-rol.

    // Constructor que recibe el repositorio; Spring lo inyecta automáticamente.
    public Usuarios_RolesService(Usuarios_RolesRepository usuariosRolesRepository) {
        this.usuariosRolesRepository = usuariosRolesRepository; // Asigna el repositorio inyectado al atributo de la clase.
    }

    // @Transactional(readOnly = true) porque solo lee asignaciones sin modificarlas.
    @Transactional(readOnly = true)
    public List<Usuarios_RolesDTO> listarTodos() { // Devuelve todos los registros de asignación usuario-rol.
        return usuariosRolesRepository.findAll() // Obtiene todas las entidades de asignación de la base de datos.
                .stream() // Convierte la lista en un flujo para transformar cada elemento.
                .map(ur -> convertirEntidadADTO(ur)) // Transforma cada entidad en su DTO equivalente.
                .collect(Collectors.toList()); // Reúne los DTOs en una lista y la devuelve.
    }

    // @Transactional(readOnly = true) porque solo consulta una asignación existente por su clave compuesta.
    @Transactional(readOnly = true)
    public Usuarios_RolesDTO buscarPorId(Long usuarioId, Long rolId) { // Busca una asignación usuario-rol por su clave compuesta (usuario + rol).
        Usuarios_Roles.UsuarioRolId id = new Usuarios_Roles.UsuarioRolId(usuarioId, rolId); // Crea el objeto de clave compuesta con usuarioId y rolId.
        Usuarios_Roles ur = usuariosRolesRepository.findById(id) // Intenta obtener la asignación por su clave compuesta (devuelve Optional).
                .orElseThrow(() -> new RuntimeException("Asignación usuario-rol no encontrada para usuario: " + usuarioId + " y rol: " + rolId)); // Si no existe, lanza excepción.
        return convertirEntidadADTO(ur); // Convierte la entidad encontrada en DTO y la devuelve.
    }

    // @Transactional(readOnly = true) porque solo verifica existencia sin escribir.
    @Transactional(readOnly = true)
    public boolean existeAsignacion(Long usuarioId, Long rolId) { // Verifica si un usuario ya tiene asignado un rol específico.
        return usuariosRolesRepository.existsByUsuarioIdAndRolId(usuarioId, rolId); // Consulta si ya existe esa combinación usuario-rol.
    }

    // @Transactional porque crea una nueva asignación usuario-rol en la base de datos.
    @Transactional
    public Usuarios_RolesDTO asignarRol(Long usuarioId, Long rolId) { // Asigna un rol a un usuario creando la relación intermedia.
        if (existeAsignacion(usuarioId, rolId)) { // Comprueba si la asignación ya existe para evitar duplicados.
            throw new RuntimeException("El usuario ya tiene asignado ese rol"); // Si existe, lanza una excepción informativa.
        }

        Usuarios_Roles ur = new Usuarios_Roles(usuarioId, rolId); // Instancia una nueva entidad de asignación usando el constructor con ambos IDs.

        Usuarios_Roles urGuardado = usuariosRolesRepository.save(ur); // Guarda la asignación en la base de datos y devuelve la entidad persistida.
        return convertirEntidadADTO(urGuardado); // Convierte la entidad guardada en DTO y la devuelve.
    }

    // @Transactional porque elimina una asignación de la base de datos.
    @Transactional
    public void removerRol(Long usuarioId, Long rolId) { // Quita el rol asignado a un usuario eliminando la relación intermedia.
        if (!existeAsignacion(usuarioId, rolId)) { // Verifica que la asignación exista antes de intentar borrarla.
            throw new RuntimeException("El usuario no tiene asignado ese rol"); // Si no existe, lanza una excepción informativa.
        }
        Usuarios_Roles.UsuarioRolId id = new Usuarios_Roles.UsuarioRolId(usuarioId, rolId); // Crea la clave compuesta para identificar la asignación.
        usuariosRolesRepository.deleteById(id); // Elimina la entidad de asignación de la base de datos usando su clave compuesta.
    }

    // @Transactional(readOnly = true) porque solo lista asignaciones sin modificarlas.
    @Transactional(readOnly = true)
    public List<Usuarios_RolesDTO> listarPorUsuario(Long usuarioId) { // Lista todos los roles asignados a un usuario específico.
        return usuariosRolesRepository.findByUsuarioId(usuarioId) // Obtiene las asignaciones de ese usuario.
                .stream() // Convierte en flujo para transformar cada entidad.
                .map(ur -> convertirEntidadADTO(ur)) // Transforma cada entidad en su DTO.
                .collect(Collectors.toList()); // Reúne los DTOs en una lista y la devuelve.
    }

    // @Transactional(readOnly = true) porque solo lista asignaciones sin modificarlas.
    @Transactional(readOnly = true)
    public List<Usuarios_RolesDTO> listarPorRol(Long rolId) { // Lista todos los usuarios que tienen asignado un rol específico.
        return usuariosRolesRepository.findByRolId(rolId) // Obtiene las asignaciones de ese rol.
                .stream() // Convierte en flujo para transformar cada entidad.
                .map(ur -> convertirEntidadADTO(ur)) // Transforma cada entidad en su DTO.
                .collect(Collectors.toList()); // Reúne los DTOs en una lista y la devuelve.
    }

    // Método privado auxiliar que convierte una entidad Usuarios_Roles en su DTO Usuarios_RolesDTO.
    private Usuarios_RolesDTO convertirEntidadADTO(Usuarios_Roles ur) {
        Usuarios_RolesDTO dto = new Usuarios_RolesDTO(); // Crea una instancia vacía del DTO.
        dto.setUsuarioId(ur.getUsuarioId()); // Copia el ID de usuario al DTO.
        dto.setRolId(ur.getRolId()); // Copia el ID de rol al DTO.
        return dto; // Devuelve el DTO poblado.
    }
}
