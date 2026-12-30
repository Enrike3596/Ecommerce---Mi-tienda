package com.tienda.tienda_online.Service; // Declara el paquete al que pertenece esta clase (agrupa clases relacionadas).

import com.tienda.tienda_online.Dtos.UsuariosDTO; // Importa el DTO que transporta los datos del usuario entre cliente y backend.
import com.tienda.tienda_online.Entity.Usuarios; // Importa la entidad JPA que representa la tabla "usuarios" en la base de datos.
import com.tienda.tienda_online.Repository.UsuariosRepository; // Importa el repositorio de Spring Data JPA para acceder a los datos de usuarios.
import org.springframework.security.crypto.password.PasswordEncoder; // Importa PasswordEncoder para hashear contraseñas con BCrypt.
import org.springframework.stereotype.Service; // Importa @Service, que marca esta clase como un componente de lógica de negocio de Spring.
import org.springframework.transaction.annotation.Transactional; // Importa @Transactional para agrupar operaciones en una transacción de base de datos.
import java.util.List; // Importa List para trabajar con colecciones de elementos.
import java.util.stream.Collectors; // Importa Collectors para transformar colecciones (por ejemplo, convertir una lista de entidades en una lista de DTOs).

@Service // @Service le dice a Spring que esta clase es un bean de servicio; Spring la instanciará y gestionará su ciclo de vida.
public class UsuariosService {

    private final UsuariosRepository usuariosRepository; // Atributo final que guarda la referencia al repositorio de usuarios (final = se asigna una sola vez).
    private final PasswordEncoder passwordEncoder; // Codificador que hashea las contraseñas antes de guardarlas en la base de datos.

    // Constructor de la clase; Spring inyecta automáticamente el repositorio y el codificador de contraseñas.
    public UsuariosService(UsuariosRepository usuariosRepository, PasswordEncoder passwordEncoder) {
        this.usuariosRepository = usuariosRepository; // Asigna el repositorio recibido al atributo de la clase.
        this.passwordEncoder = passwordEncoder; // Asigna el codificador de contraseñas recibido.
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
        // Valida que el ID no sea nulo antes de consultar.
        if (id == null) { // Si el ID es nulo, no se puede buscar en la base de datos.
            throw new IllegalArgumentException("El ID del usuario no puede ser nulo"); // Lanza una excepción de argumento inválido.
        }
        Usuarios usuario = usuariosRepository.findById(id) // Intenta obtener el usuario por su ID; devuelve un Optional (puede estar vacío).
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado con id: " + id)); // Si no existe, lanza una excepción con un mensaje descriptivo.
        return convertirEntidadADTO(usuario); // Convierte la entidad encontrada en su DTO y lo devuelve.
    }

    // @Transactional(readOnly = true) porque solo realiza una consulta de existencia.
    @Transactional(readOnly = true)
    public boolean existePorEmail(String email) { // Verifica si ya existe un usuario con ese correo electrónico.
        // Valida que el email no sea nulo ni esté vacío antes de consultar.
        if (email == null || email.isBlank()) { // Si el email es nulo o está en blanco, no existe.
            return false; // Devuelve false porque no hay email válido para buscar.
        }
        return usuariosRepository.existsByEmailIgnoreCase(email); // Consulta al repositorio si existe un correo ignorando mayúsculas/minúsculas.
    }

    // Valida que el correo electrónico tenga un formato válido antes de usarlo.
    private boolean esEmailValido(String email) { // Método privado que verifica el formato del correo electrónico.
        if (email == null || email.isBlank()) { // Si el email es nulo o vacío, no es válido.
            return false; // Devuelve false inmediatamente.
        }
        // Expresión regular básica para validar formato de correo: texto@dominio.extensión
        String patronEmail = "^[A-Za-z0-9+_.-]+@(.+)$"; // Patrón que requiere una arroba y un dominio después de ella.
        return email.matches(patronEmail); // Devuelve true si el email cumple el patrón, false en caso contrario.
    }

    // @Transactional sin readOnly porque esta operación escribe (crea) un nuevo usuario en la base de datos.
    @Transactional
    public UsuariosDTO crear(UsuariosDTO dto) { // Crea un nuevo usuario a partir de los datos recibidos en el DTO.
        // Valida que el DTO no sea nulo.
        if (dto == null) { // Si no se envió ningún DTO, no se puede crear el usuario.
            throw new IllegalArgumentException("Los datos del usuario no pueden ser nulos"); // Lanza una excepción de argumento inválido.
        }

        // Valida que el nombre no sea nulo ni esté vacío.
        if (dto.getNombre() == null || dto.getNombre().isBlank()) { // Si el nombre falta, el usuario no es válido.
            throw new IllegalArgumentException("El nombre del usuario es obligatorio"); // Lanza una excepción informando el campo requerido.
        }

        // Valida que el correo no sea nulo ni esté vacío.
        if (dto.getEmail() == null || dto.getEmail().isBlank()) { // Si el correo falta, el usuario no es válido.
            throw new IllegalArgumentException("El correo electrónico es obligatorio"); // Lanza una excepción informando el campo requerido.
        }

        // Valida que el correo tenga un formato correcto.
        if (!esEmailValido(dto.getEmail())) { // Si el formato del correo no es válido según la expresión regular.
            throw new IllegalArgumentException("El correo electrónico no tiene un formato válido: " + dto.getEmail()); // Lanza una excepción con el correo inválido.
        }

        // Valida que la contraseña no sea nula ni esté vacía y tenga longitud mínima.
        if (dto.getPassword() == null || dto.getPassword().isBlank()) { // Si la contraseña falta, no se puede crear el usuario.
            throw new IllegalArgumentException("La contraseña es obligatoria"); // Lanza una excepción informando el campo requerido.
        }
        if (dto.getPassword().length() < 8) { // Si la contraseña tiene menos de 8 caracteres, es insegura.
            throw new IllegalArgumentException("La contraseña debe tener al menos 8 caracteres"); // Lanza una excepción indicando la longitud mínima.
        }

        // Comprueba si el correo ya está registrado para evitar duplicados.
        if (existePorEmail(dto.getEmail())) { // Si ya existe un usuario con ese correo (ignorando mayúsculas/minúsculas).
            throw new RuntimeException("El correo electrónico ya está registrado: " + dto.getEmail()); // Lanza una excepción informando el conflicto.
        }

        Usuarios usuario = new Usuarios(); // Instancia una nueva entidad de usuario vacía.
        usuario.setNombre(dto.getNombre().trim()); // Asigna el nombre del DTO a la entidad, eliminando espacios sobrantes.
        usuario.setEmail(dto.getEmail().toLowerCase().trim()); // Asigna el correo en minúsculas y sin espacios para estandarizarlo.
        usuario.setPasswordHash(passwordEncoder.encode(dto.getPassword())); // Hashea la contraseña con BCrypt antes de guardarla (nunca se guarda en texto plano).
        usuario.setVerificado(dto.getVerificado() != null ? dto.getVerificado() : false); // Asigna si está verificado; si es null, usa false por defecto.
        usuario.setActivo(dto.getActivo() != null ? dto.getActivo() : true); // Asigna si está activo; si es null, usa true por defecto.

        Usuarios usuarioGuardado = usuariosRepository.save(usuario); // Guarda la entidad en la base de datos y devuelve la entidad persistida (con ID generado).
        return convertirEntidadADTO(usuarioGuardado); // Convierte la entidad guardada en DTO y la devuelve al llamador.
    }

    // @Transactional porque modifica un usuario existente en la base de datos.
    @Transactional
    public UsuariosDTO actualizar(Long id, UsuariosDTO dto) { // Actualiza los datos de un usuario existente identificado por su ID.
        // Valida que el ID no sea nulo.
        if (id == null) { // Si el ID es nulo, no se puede identificar al usuario a actualizar.
            throw new IllegalArgumentException("El ID del usuario no puede ser nulo"); // Lanza una excepción de argumento inválido.
        }

        // Valida que el DTO no sea nulo.
        if (dto == null) { // Si no se envió ningún DTO, no hay datos para actualizar.
            throw new IllegalArgumentException("Los datos del usuario no pueden ser nulos"); // Lanza una excepción de argumento inválido.
        }

        Usuarios usuario = usuariosRepository.findById(id) // Busca el usuario existente por su ID.
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado con id: " + id)); // Si no existe, lanza una excepción.

        // Valida que el nombre no sea nulo ni vacío antes de asignarlo.
        if (dto.getNombre() != null && !dto.getNombre().isBlank()) { // Si se envió un nombre válido...
            usuario.setNombre(dto.getNombre().trim()); // ...se actualiza el nombre eliminando espacios sobrantes.
        }

        // Valida y actualiza el correo si se envió uno nuevo y es diferente al actual.
        if (dto.getEmail() != null && !dto.getEmail().isBlank()) { // Si se envió un correo válido...
            if (!esEmailValido(dto.getEmail())) { // ...y si el formato del correo no es válido...
                throw new IllegalArgumentException("El correo electrónico no tiene un formato válido: " + dto.getEmail()); // ...se lanza una excepción.
            }
            String emailNuevo = dto.getEmail().toLowerCase().trim(); // Estandariza el nuevo correo a minúsculas sin espacios.
            if (!emailNuevo.equals(usuario.getEmail())) { // Si el correo cambió respecto al original...
                if (existePorEmail(emailNuevo)) { // ...comprueba si ya lo usa otro usuario para evitar duplicados.
                    throw new RuntimeException("El correo electrónico ya está registrado por otro usuario: " + emailNuevo); // Lanza una excepción si hay conflicto.
                }
                usuario.setEmail(emailNuevo); // Asigna el nuevo correo estandarizado a la entidad.
            }
        }

        // Valida y actualiza la contraseña solo si se envió una nueva y no está vacía.
        if (dto.getPassword() != null && !dto.getPassword().isBlank()) { // Si se envió una contraseña nueva y no está en blanco...
            if (dto.getPassword().length() < 8) { // ...y si tiene menos de 8 caracteres...
                throw new IllegalArgumentException("La contraseña debe tener al menos 8 caracteres"); // ...se lanza una excepción indicando la longitud mínima.
            }
            usuario.setPasswordHash(passwordEncoder.encode(dto.getPassword())); // ...se hashea la contraseña con BCrypt antes de actualizarla.
        }

        usuario.setVerificado(dto.getVerificado()); // Actualiza el estado de verificación del correo.
        usuario.setActivo(dto.getActivo()); // Actualiza si la cuenta está activa o desactivada.

        Usuarios usuarioActualizado = usuariosRepository.save(usuario); // Persiste los cambios en la base de datos y devuelve la entidad actualizada.
        return convertirEntidadADTO(usuarioActualizado); // Convierte la entidad actualizada en DTO y la devuelve.
    }

    // @Transactional porque elimina un registro de la base de datos.
    @Transactional
    public void eliminar(Long id) { // Elimina un usuario de la base de datos por su ID.
        // Valida que el ID no sea nulo.
        if (id == null) { // Si el ID es nulo, no se puede identificar al usuario a eliminar.
            throw new IllegalArgumentException("El ID del usuario no puede ser nulo"); // Lanza una excepción de argumento inválido.
        }

        // Verifica primero si el usuario existe para evitar intentar borrar algo que no está.
        if (!usuariosRepository.existsById(id)) { // Si no existe un usuario con ese ID...
            throw new RuntimeException("Usuario no encontrado con id: " + id); // ...se lanza una excepción informativa.
        }
        usuariosRepository.deleteById(id); // Borra el registro del usuario identificador por ese ID en la base de datos.
    }

    // @Transactional porque desactiva un usuario (borrado lógico) sin eliminarlo físicamente de la base de datos.
    @Transactional
    public UsuariosDTO desactivar(Long id) { // Desactiva la cuenta de un usuario estableciendo activo = false sin borrar el registro.
        // Valida que el ID no sea nulo.
        if (id == null) { // Si el ID es nulo, no se puede identificar al usuario a desactivar.
            throw new IllegalArgumentException("El ID del usuario no puede ser nulo"); // Lanza una excepción de argumento inválido.
        }

        Usuarios usuario = usuariosRepository.findById(id) // Busca el usuario existente por su ID.
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado con id: " + id)); // Si no existe, lanza una excepción.

        usuario.setActivo(false); // Establece el campo activo en false para desactivar la cuenta (borrado lógico).
        Usuarios usuarioDesactivado = usuariosRepository.save(usuario); // Persiste el cambio en la base de datos y devuelve la entidad actualizada.
        return convertirEntidadADTO(usuarioDesactivado); // Convierte la entidad desactivada en DTO y la devuelve.
    }

    // @Transactional(readOnly = true) porque solo consulta un usuario por correo sin modificarlo.
    @Transactional(readOnly = true)
    public UsuariosDTO buscarPorEmail(String email) { // Busca un usuario por su correo electrónico ignorando mayúsculas y minúsculas.
        // Valida que el email no sea nulo ni vacío.
        if (email == null || email.isBlank()) { // Si el email falta, no se puede buscar.
            throw new IllegalArgumentException("El correo electrónico no puede ser nulo ni vacío"); // Lanza una excepción de argumento inválido.
        }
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
