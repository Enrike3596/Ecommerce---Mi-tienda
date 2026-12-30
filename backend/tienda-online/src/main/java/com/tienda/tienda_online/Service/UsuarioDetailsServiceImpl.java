package com.tienda.tienda_online.service; // Paquete que agrupa los servicios de logica de negocio (minuscula para consistencia).

import com.tienda.tienda_online.Entity.Usuarios; // Importa la entidad de usuarios de la base de datos.
import com.tienda.tienda_online.Repository.UsuariosRepository; // Importa el repositorio para acceder a usuarios.
import org.springframework.beans.factory.annotation.Autowired; // Importa @Autowired para inyectar dependencias.
import org.springframework.security.core.authority.SimpleGrantedAuthority; // Importa SimpleGrantedAuthority para representar un rol/permiso.
import org.springframework.security.core.userdetails.User; // Importa User de Spring Security (implementacion de UserDetails).
import org.springframework.security.core.userdetails.UserDetails; // Importa UserDetails, la interfaz que representa al usuario autenticado.
import org.springframework.security.core.userdetails.UserDetailsService; // Importa UserDetailsService, interfaz para cargar usuarios por username.
import org.springframework.security.core.userdetails.UsernameNotFoundException; // Importa UsernameNotFoundException para cuando no se encuentra el usuario.
import org.springframework.stereotype.Service; // Importa @Service para marcar esta clase como servicio de logica de negocio.
import java.util.Collections; // Importa Collections para crear listas vacías o con un solo elemento.

/**
 * Servicio que carga los detalles de un usuario desde la base de datos
 * para ser utilizado por Spring Security durante la autenticacion JWT.
 */
@Service // Marca esta clase como servicio de Spring.
public class UsuarioDetailsServiceImpl implements UserDetailsService {

    private final UsuariosRepository usuariosRepository; // Repositorio para buscar usuarios en la base de datos.

    // Constructor que recibe el repositorio; Spring lo inyecta automaticamente.
    @Autowired
    public UsuarioDetailsServiceImpl(UsuariosRepository usuariosRepository) {
        this.usuariosRepository = usuariosRepository; // Guarda el repositorio para usarlo en el metodo loadUserByUsername.
    }

    /**
     * Carga un usuario por su nombre de usuario (email en este caso).
     * Spring Security llama a este metodo durante la autenticacion para verificar
     * que el usuario existe y obtener sus roles.
     *
     * @param username Email del usuario a buscar.
     * @return UserDetails con la informacion del usuario y sus autoridades.
     * @throws UsernameNotFoundException Si el usuario no existe en la base de datos.
     */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // Busca el usuario por email ignorando mayusculas y minusculas.
        Usuarios usuario = usuariosRepository.findByEmailIgnoreCase(username)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado con email: " + username));

        // Crea un objeto User de Spring Security con:
        // - email como username
        // - passwordHash como password (ya esta hasheado en la base de datos)
        // - true, true, true, true para indicar que la cuenta esta activa, no bloqueada, credenciales no expiradas y cuenta no expirada
        // - una lista con el rol del usuario (ej. ROLE_CLIENTE, ROLE_ADMIN)
        return new User(
                usuario.getEmail(), // Username (email del usuario).
                usuario.getPasswordHash(), // Password (hash almacenado en BD).
                true, // Account non-expired.
                true, // Account non-locked.
                true, // Credentials non-expired.
                true, // Account enabled.
                Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + usuario.getEmail())) // Autoridades/roles (usamos el email como identificador simple).
        );
    }
}
