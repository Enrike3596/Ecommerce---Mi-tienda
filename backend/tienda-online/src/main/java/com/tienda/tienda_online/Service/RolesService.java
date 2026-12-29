package com.tienda.tienda_online.Service; // Declara el paquete al que pertenece esta clase.

import com.tienda.tienda_online.Dtos.RolesDTO; // Importa el DTO que transporta los datos del rol entre cliente y backend.
import com.tienda.tienda_online.Entity.Roles; // Importa la entidad JPA que representa la tabla "roles" en la base de datos.
import com.tienda.tienda_online.Repository.RolesRepository; // Importa el repositorio de Spring Data JPA para acceder a los datos de roles.
import org.springframework.stereotype.Service; // Importa @Service para marcar esta clase como componente de lógica de negocio de Spring.
import org.springframework.transaction.annotation.Transactional; // Importa @Transactional para gestionar transacciones de base de datos.
import java.util.List; // Importa List para trabajar con colecciones.
import java.util.Optional; // Importa Optional para manejar valores que pueden estar ausentes de forma segura.
import java.util.stream.Collectors; // Importa Collectors para transformar colecciones (entidades a DTOs).

@Service // @Service indica a Spring que esta clase es un bean de servicio gestionado por el contenedor.
public class RolesService {

    private final RolesRepository rolesRepository; // Atributo final que almacena la referencia al repositorio de roles.

    // Constructor que recibe el repositorio; Spring lo inyecta automáticamente al crear el servicio.
    public RolesService(RolesRepository rolesRepository) {
        this.rolesRepository = rolesRepository; // Asigna el repositorio inyectado al atributo de la clase.
    }

    // @Transactional(readOnly = true) porque solo lee datos sin modificarlos.
    @Transactional(readOnly = true)
    public List<RolesDTO> listarTodos() { // Devuelve una lista de DTOs con todos los roles registrados.
        return rolesRepository.findAll() // Obtiene todas las entidades de rol de la base de datos.
                .stream() // Convierte la lista en un flujo para transformar cada elemento.
                .map(rol -> convertirEntidadADTO(rol)) // Transforma cada entidad de rol en su DTO equivalente.
                .collect(Collectors.toList()); // Reúne los DTOs en una lista y la devuelve.
    }

    // @Transactional(readOnly = true) porque solo consulta un rol existente.
    @Transactional(readOnly = true)
    public RolesDTO buscarPorId(Long id) { // Busca un rol por su ID y devuelve su DTO.
        Roles rol = rolesRepository.findById(id) // Intenta obtener el rol por su ID (devuelve Optional).
                .orElseThrow(() -> new RuntimeException("Rol no encontrado con id: " + id)); // Si no existe, lanza una excepción descriptiva.
        return convertirEntidadADTO(rol); // Convierte la entidad encontrada en DTO y la devuelve.
    }

    // @Transactional(readOnly = true) porque solo verifica existencia sin escribir.
    @Transactional(readOnly = true)
    public boolean existePorNombre(String nombre) { // Verifica si ya existe un rol con ese nombre.
        return rolesRepository.existsByNombreIgnoreCase(nombre); // Consulta si existe un rol ignorando mayúsculas/minúsculas.
    }

    // @Transactional porque crea un nuevo rol en la base de datos.
    @Transactional
    public RolesDTO crear(RolesDTO dto) { // Crea un nuevo rol a partir de los datos del DTO.
        if (existePorNombre(dto.getNombre())) { // Comprueba si el nombre del rol ya está registrado.
            throw new RuntimeException("El rol ya existe: " + dto.getNombre()); // Si existe, lanza una excepción para evitar duplicados.
        }

        Roles rol = new Roles(); // Instancia una nueva entidad de rol vacía.
        rol.setNombre(dto.getNombre()); // Asigna el nombre del DTO a la entidad.
        rol.setDescripcion(dto.getDescripcion()); // Asigna la descripción del DTO a la entidad.

        Roles rolGuardado = rolesRepository.save(rol); // Guarda la entidad en la base de datos y devuelve la entidad persistida.
        return convertirEntidadADTO(rolGuardado); // Convierte la entidad guardada en DTO y la devuelve.
    }

    // @Transactional porque modifica un rol existente en la base de datos.
    @Transactional
    public RolesDTO actualizar(Long id, RolesDTO dto) { // Actualiza los datos de un rol existente identificado por su ID.
        Roles rol = rolesRepository.findById(id) // Busca el rol existente por su ID.
                .orElseThrow(() -> new RuntimeException("Rol no encontrado con id: " + id)); // Si no existe, lanza una excepción.

        rol.setNombre(dto.getNombre()); // Actualiza el nombre con el valor recibido en el DTO.
        rol.setDescripcion(dto.getDescripcion()); // Actualiza la descripción con el valor recibido en el DTO.

        Roles rolActualizado = rolesRepository.save(rol); // Persiste los cambios y devuelve la entidad actualizada.
        return convertirEntidadADTO(rolActualizado); // Convierte la entidad actualizada en DTO y la devuelve.
    }

    // @Transactional porque elimina un registro de la base de datos.
    @Transactional
    public void eliminar(Long id) { // Elimina un rol de la base de datos por su ID.
        if (!rolesRepository.existsById(id)) { // Verifica si el rol existe antes de intentar borrarlo.
            throw new RuntimeException("Rol no encontrado con id: " + id); // Si no existe, lanza una excepción informativa.
        }
        rolesRepository.deleteById(id); // Borra el registro del rol con ese ID de la base de datos.
    }

    // @Transactional(readOnly = true) porque solo busca un rol por nombre sin modificarlo.
    @Transactional(readOnly = true)
    public RolesDTO buscarPorNombre(String nombre) { // Busca un rol por su nombre ignorando mayúsculas y minúsculas.
        Roles rol = rolesRepository.findByNombreIgnoreCase(nombre) // Consulta al repositorio el rol con ese nombre.
                .orElseThrow(() -> new RuntimeException("Rol no encontrado con nombre: " + nombre)); // Si no lo encuentra, lanza una excepción.
        return convertirEntidadADTO(rol); // Convierte la entidad en DTO y la devuelve.
    }

    // Método privado auxiliar que convierte una entidad Roles en su DTO RolesDTO.
    private RolesDTO convertirEntidadADTO(Roles rol) {
        RolesDTO dto = new RolesDTO(); // Crea una instancia vacía del DTO.
        dto.setId(rol.getId()); // Copia el ID de la entidad al DTO.
        dto.setNombre(rol.getNombre()); // Copia el nombre de la entidad al DTO.
        dto.setDescripcion(rol.getDescripcion()); // Copia la descripción de la entidad al DTO.
        return dto; // Devuelve el DTO poblado.
    }
}
