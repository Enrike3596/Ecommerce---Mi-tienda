package com.tienda.tienda_online.Service; // Declara el paquete al que pertenece esta clase.

import com.tienda.tienda_online.Dtos.RolesDTO; // Importa el DTO que transporta los datos del rol entre cliente y backend.
import com.tienda.tienda_online.Entity.Roles; // Importa la entidad JPA que representa la tabla "roles" en la base de datos.
import com.tienda.tienda_online.Repository.RolesRepository; // Importa el repositorio de Spring Data JPA para acceder a los datos de roles.
import org.springframework.stereotype.Service; // Importa @Service para marcar esta clase como componente de lógica de negocio de Spring.
import org.springframework.transaction.annotation.Transactional; // Importa @Transactional para gestionar transacciones de base de datos.
import java.util.List; // Importa List para trabajar con colecciones.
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
        // Valida que el ID no sea nulo antes de consultar.
        if (id == null) { // Si el ID es nulo, no se puede buscar en la base de datos.
            throw new IllegalArgumentException("El ID del rol no puede ser nulo"); // Lanza una excepción de argumento inválido.
        }
        Roles rol = rolesRepository.findById(id) // Intenta obtener el rol por su ID (devuelve Optional).
                .orElseThrow(() -> new RuntimeException("Rol no encontrado con id: " + id)); // Si no existe, lanza una excepción descriptiva.
        return convertirEntidadADTO(rol); // Convierte la entidad encontrada en DTO y la devuelve.
    }

    // @Transactional(readOnly = true) porque solo verifica existencia sin escribir.
    @Transactional(readOnly = true)
    public boolean existePorNombre(String nombre) { // Verifica si ya existe un rol con ese nombre.
        // Valida que el nombre no sea nulo ni esté vacío antes de consultar.
        if (nombre == null || nombre.isBlank()) { // Si el nombre es nulo o vacío, no existe.
            return false; // Devuelve false porque no hay nombre válido para buscar.
        }
        return rolesRepository.existsByNombreIgnoreCase(nombre); // Consulta si existe un rol ignorando mayúsculas/minúsculas.
    }

    // @Transactional porque crea un nuevo rol en la base de datos.
    @Transactional
    public RolesDTO crear(RolesDTO dto) { // Crea un nuevo rol a partir de los datos del DTO.
        // Valida que el DTO no sea nulo.
        if (dto == null) { // Si no se envió ningún DTO, no se puede crear el rol.
            throw new IllegalArgumentException("Los datos del rol no pueden ser nulos"); // Lanza una excepción de argumento inválido.
        }

        // Valida que el nombre no sea nulo ni esté vacío.
        if (dto.getNombre() == null || dto.getNombre().isBlank()) { // Si el nombre falta, el rol no es válido.
            throw new IllegalArgumentException("El nombre del rol es obligatorio"); // Lanza una excepción informando el campo requerido.
        }

        // Valida que el nombre no supere la longitud máxima permitida (50 caracteres según la entidad).
        if (dto.getNombre().length() > 50) { // Si el nombre excede 50 caracteres, es demasiado largo.
            throw new IllegalArgumentException("El nombre del rol no puede exceder los 50 caracteres"); // Lanza una excepción indicando el límite.
        }

        // Estandariza el nombre del rol en mayúsculas (por ejemplo: ADMIN, CLIENTE, VENDEDOR).
        String nombreEstandarizado = dto.getNombre().trim().toUpperCase(); // Elimina espacios y convierte a mayúsculas.

        // Comprueba si el nombre del rol ya está registrado (ignorando mayúsculas/minúsculas) para evitar duplicados.
        if (existePorNombre(nombreEstandarizado)) { // Si ya existe un rol con ese nombre...
            throw new RuntimeException("El rol ya existe: " + nombreEstandarizado); // ...se lanza una excepción para evitar duplicados.
        }

        Roles rol = new Roles(); // Instancia una nueva entidad de rol vacía.
        rol.setNombre(nombreEstandarizado); // Asigna el nombre estandarizado (mayúsculas) a la entidad.

        // Valida y asigna la descripción si se envió una y no excede la longitud máxima (200 caracteres según la entidad).
        if (dto.getDescripcion() != null && !dto.getDescripcion().isBlank()) { // Si se envió una descripción válida...
            if (dto.getDescripcion().length() > 200) { // ...y si excede 200 caracteres...
                throw new IllegalArgumentException("La descripción del rol no puede exceder los 200 caracteres"); // ...se lanza una excepción.
            }
            rol.setDescripcion(dto.getDescripcion().trim()); // ...se asigna la descripción eliminando espacios sobrantes.
        } else { // Si no se envió descripción...
            rol.setDescripcion(null); // ...se asigna null (el campo es opcional en la base de datos).
        }

        Roles rolGuardado = rolesRepository.save(rol); // Guarda la entidad en la base de datos y devuelve la entidad persistida.
        return convertirEntidadADTO(rolGuardado); // Convierte la entidad guardada en DTO y la devuelve.
    }

    // @Transactional porque modifica un rol existente en la base de datos.
    @Transactional
    public RolesDTO actualizar(Long id, RolesDTO dto) { // Actualiza los datos de un rol existente identificado por su ID.
        // Valida que el ID no sea nulo.
        if (id == null) { // Si el ID es nulo, no se puede identificar al rol a actualizar.
            throw new IllegalArgumentException("El ID del rol no puede ser nulo"); // Lanza una excepción de argumento inválido.
        }

        // Valida que el DTO no sea nulo.
        if (dto == null) { // Si no se envió ningún DTO, no hay datos para actualizar.
            throw new IllegalArgumentException("Los datos del rol no pueden ser nulos"); // Lanza una excepción de argumento inválido.
        }

        Roles rol = rolesRepository.findById(id) // Busca el rol existente por su ID.
                .orElseThrow(() -> new RuntimeException("Rol no encontrado con id: " + id)); // Si no existe, lanza una excepción.

        // Valida y actualiza el nombre si se envió uno nuevo y no está vacío.
        if (dto.getNombre() != null && !dto.getNombre().isBlank()) { // Si se envió un nombre válido...
            if (dto.getNombre().length() > 50) { // ...y si excede 50 caracteres...
                throw new IllegalArgumentException("El nombre del rol no puede exceder los 50 caracteres"); // ...se lanza una excepción.
            }
            String nombreNuevo = dto.getNombre().trim().toUpperCase(); // Estandariza el nuevo nombre en mayúsculas sin espacios.
            if (!nombreNuevo.equals(rol.getNombre())) { // Si el nombre cambió respecto al original...
                if (existePorNombre(nombreNuevo)) { // ...comprueba si ya lo usa otro rol para evitar duplicados.
                    throw new RuntimeException("El rol ya existe: " + nombreNuevo); // Lanza una excepción si hay conflicto.
                }
                rol.setNombre(nombreNuevo); // Asigna el nuevo nombre estandarizado a la entidad.
            }
        }

        // Valida y actualiza la descripción si se envió una nueva.
        if (dto.getDescripcion() != null && !dto.getDescripcion().isBlank()) { // Si se envió una descripción válida...
            if (dto.getDescripcion().length() > 200) { // ...y si excede 200 caracteres...
                throw new IllegalArgumentException("La descripción del rol no puede exceder los 200 caracteres"); // ...se lanza una excepción.
            }
            rol.setDescripcion(dto.getDescripcion().trim()); // ...se actualiza la descripción eliminando espacios sobrantes.
        }

        Roles rolActualizado = rolesRepository.save(rol); // Persiste los cambios y devuelve la entidad actualizada.
        return convertirEntidadADTO(rolActualizado); // Convierte la entidad actualizada en DTO y la devuelve.
    }

    // @Transactional porque elimina un registro de la base de datos.
    @Transactional
    public void eliminar(Long id) { // Elimina un rol de la base de datos por su ID.
        // Valida que el ID no sea nulo.
        if (id == null) { // Si el ID es nulo, no se puede identificar al rol a eliminar.
            throw new IllegalArgumentException("El ID del rol no puede ser nulo"); // Lanza una excepción de argumento inválido.
        }

        // Verifica si el rol existe antes de intentar borrarlo.
        if (!rolesRepository.existsById(id)) { // Si no existe un rol con ese ID...
            throw new RuntimeException("Rol no encontrado con id: " + id); // ...se lanza una excepción informativa.
        }
        rolesRepository.deleteById(id); // Borra el registro del rol con ese ID de la base de datos.
    }

    // @Transactional(readOnly = true) porque solo busca un rol por nombre sin modificarlo.
    @Transactional(readOnly = true)
    public RolesDTO buscarPorNombre(String nombre) { // Busca un rol por su nombre ignorando mayúsculas y minúsculas.
        // Valida que el nombre no sea nulo ni vacío.
        if (nombre == null || nombre.isBlank()) { // Si el nombre falta, no se puede buscar.
            throw new IllegalArgumentException("El nombre del rol no puede ser nulo ni vacío"); // Lanza una excepción de argumento inválido.
        }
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
