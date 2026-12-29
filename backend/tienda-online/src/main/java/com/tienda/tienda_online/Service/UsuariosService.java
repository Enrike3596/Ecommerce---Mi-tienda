package com.tienda.tienda_online.Service; // Declara el paquete al que pertenece esta clase (agrupa clases relacionadas).

import com.tienda.tienda_online.Dtos.UsuariosDTO; // Importa el DTO que transporta los datos del usuario entre cliente y backend.
import com.tienda.tienda_online.Entity.Usuarios; // Importa la entidad JPA que representa la tabla "usuarios" en la base de datos.
import com.tienda.tienda_online.Repository.UsuariosRepository; // Importa el repositorio de Spring Data JPA para acceder a los datos de usuarios.
import org.springframework.beans.factory.annotation.Autowired; // Importa @Autowired para inyectar dependencias automáticamente (alternativa al constructor).
import org.springframework.stereotype.Service; // Importa @Service, que marca esta clase como un componente de lógica de negocio de Spring.
import org.springframework.transaction.annotation.Transactional; // Importa @Transactional para agrupar operaciones en una transacción de base de datos.
import java.util.List; // Importa List para trabajar con colecciones de elementos.
import java.util.Optional; // Importa Optional para manejar de forma segura valores que pueden estar ausentes (evita NullPointerException).
import java.util.stream.Collectors; // Importa Collectors para transformar colecciones (por ejemplo, convertir una lista de entidades en una lista de DTOs).

@Service // @Service le dice a Spring que esta clase es un bean de servicio; Spring la instanciará y gestionará su ciclo de vida.
public class UsuariosService {

    private final UsuariosRepository usuariosRepository; // Atributo final que guarda la referencia al repositorio de usuarios (final = se asigna una sola vez).

    // Constructor de la clase; Spring lo usa para inyectar automáticamente el repositorio mediante inyección de dependencias.
    public UsuariosService(UsuariosRepository usuariosRepository) {
        this.usuariosRepository = usuariosRepository; // Asigna el repositorio recibido al atributo de la clase para usarlo en los métodos.
    }

    // @Transactional(readOnly = true) indica que esta operación solo lee datos y no los modifica, optimizando la transacción.
    @Transactional(readOnly = true)
    public List<UsuariosDTO> listarTodos() { // Método que devuelve una lista de DTOs de todos los usuarios registrados.
        return usuariosRepository.findAll() // Llama al repositorio para obtener todas las entidades de usuarios de la base de datos.
                .stream() // Convierte la lista de entidades en un flujo (stream) para poder transformarla.
                .map(usuario -> convertirEntidadADTO(usuario)) // Transforma cada entidad de usuario en su DTO equivalente usando el método privado.
                .collect(Collectors.toList()); // Reúne los DTOs transformados en una nueva lista y la devuelve.
    }

    // @Transactional(readOnly = true) porque solo consulta un usuario existente sin modificar nada.
    @Transactional(readOnly = true)
    public UsuariosDTO buscarPorId(Long id) { // Busca un usuario por su ID y devuelve su DTO.
        Usuarios usuario = usuariosRepository.findById(id) // Intenta obtener el usuario por su ID; devuelve un Optional (puede estar vacío).
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado con id: " + id)); // Si no existe, lanza una excepción con un mensaje descriptivo.
        return convertirEntidadADTO(usuario); // Convierte la entidad encontrada en su DTO y lo devuelve.
    }

    // @Transactional(readOnly = true) porque solo realiza una consulta de existencia.
    @Transactional(readOnly = true)
    public boolean existePorEmail(String email) { // Verifica si ya existe un usuario con ese correo electrónico.
        return usuariosRepository.existsByEmailIgnoreCase(email); // Consulta al repositorio si existe un correo ignorando mayúsculas/minúsculas.
    }

    // @Transactional sin readOnly porque esta operación escribe (crea) un nuevo usuario en la base de datos.
    @Transactional
    public UsuariosDTO crear(UsuariosDTO dto) { // Crea un nuevo usuario a partir de los datos recibidos en el DTO.
        if (existePorEmail(dto.getEmail())) { // Comprueba si el correo ya está registrado para evitar duplicados.
            throw new RuntimeException("El correo electrónico ya está registrado: " + dto.getEmail()); // Si ya existe, lanza una excepción informando el conflicto.
        }

        Usuarios usuario = new Usuarios(); // Instancia una nueva entidad de usuario vacía.
        usuario.setNombre(dto.getNombre()); // Asigna el nombre del DTO a la entidad.
        usuario.setEmail(dto.getEmail()); // Asigna el correo del DTO a la entidad.
        usuario.setPasswordHash(dto.getPassword()); // Asigna la contraseña; en un entorno real aquí se aplicaría un hash de seguridad.
        usuario.setVerificado(dto.getVerificado() != null ? dto.getVerificado() : false); // Asigna si está verificado; si es null, usa false por defecto.
        usuario.setActivo(dto.getActivo() != null ? dto.getActivo() : true); // Asigna si está activo; si es null, usa true por defecto.

        Usuarios usuarioGuardado = usuariosRepository.save(usuario); // Guarda la entidad en la base de datos y devuelve la entidad persistida (con ID generado).
        return convertirEntidadADTO(usuarioGuardado); // Convierte la entidad guardada en DTO y la devuelve al llamador.
    }

    // @Transactional porque modifica un usuario existente en la base de datos.
    @Transactional
    public UsuariosDTO actualizar(Long id, UsuariosDTO dto) { // Actualiza los datos de un usuario existente identificado por su ID.
        Usuarios usuario = usuariosRepository.findById(id) // Busca el usuario existente por su ID.
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado con id: " + id)); // Si no existe, lanza una excepción.

        usuario.setNombre(dto.getNombre()); // Actualiza el nombre con el valor recibido en el DTO.
        usuario.setEmail(dto.getEmail()); // Actualiza el correo con el valor recibido en el DTO.
        if (dto.getPassword() != null && !dto.getPassword().isBlank()) { // Si se envió una contraseña nueva y no está en blanco...
            usuario.setPasswordHash(dto.getPassword()); // ...se actualiza el hash de la contraseña (en producción se debería hashear).
        }
        usuario.setVerificado(dto.getVerificado()); // Actualiza el estado de verificación del correo.
        usuario.setActivo(dto.getActivo()); // Actualiza si la cuenta está activa o desactivada.

        Usuarios usuarioActualizado = usuariosRepository.save(usuario); // Persiste los cambios en la base de datos y devuelve la entidad actualizada.
        return convertirEntidadADTO(usuarioActualizado); // Convierte la entidad actualizada en DTO y la devuelve.
    }

    // @Transactional porque elimina un registro de la base de datos.
    @Transactional
    public void eliminar(Long id) { // Elimina un usuario de la base de datos por su ID.
        if (!usuariosRepository.existsById(id)) { // Verifica primero si el usuario existe para evitar intentar borrar algo que no está.
            throw new RuntimeException("Usuario no encontrado con id: " + id); // Si no existe, lanza una excepción informativa.
        }
        usuariosRepository.deleteById(id); // Borra el registro del usuario identificador por ese ID en la base de datos.
    }

    // @Transactional(readOnly = true) porque solo consulta un usuario por correo sin modificarlo.
    @Transactional(readOnly = true)
    public UsuariosDTO buscarPorEmail(String email) { // Busca un usuario por su correo electrónico ignorando mayúsculas y minúsculas.
        Usuarios usuario = usuariosRepository.findByEmailIgnoreCase(email) // Consulta al repositorio el usuario con ese correo.
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado con email: " + email)); // Si no lo encuentra, lanza una excepción.
        return convertirEntidadADTO(usuario); // Convierte la entidad encontrada en su DTO y lo devuelve.
    }

    // Método privado auxiliar que convierte una entidad Usuarios en su DTO UsuariosDTO.
    private UsuariosDTO convertirEntidadADTO(Usuarios usuario) {
        UsuariosDTO dto = new UsuariosDTO(); // Crea una instancia vacía del DTO.
        dto.setId(usuario.getId()); // Copia el ID de la entidad al DTO.
        dto.setNombre(usuario.getNombre()); // Copia el nombre de la entidad al DTO.
        dto.setEmail(usuario.getEmail()); // Copia el correo de la entidad al DTO.
        // Nota: la contraseña (passwordHash) no se copia al DTO por razones de seguridad (no se expone al cliente).
        dto.setVerificado(usuario.getVerificado()); // Copia el estado de verificación al DTO.
        dto.setActivo(usuario.getActivo()); // Copia si la cuenta está activa al DTO.
        dto.setCreadoEn(usuario.getCreadoEn()); // Copia la fecha de creación al DTO.
        dto.setActualizadoEn(usuario.getActualizadoEn()); // Copia la fecha de última actualización al DTO.
        return dto; // Devuelve el DTO completamente poblado.
    }
}
