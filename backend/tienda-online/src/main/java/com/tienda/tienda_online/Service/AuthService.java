package com.tienda.tienda_online.service; // Paquete que agrupa los servicios de logica de negocio.

import com.tienda.tienda_online.Dtos.AuthResponseDTO; // DTO con la respuesta de autenticacion (token, tipo, email, nombre).
import com.tienda.tienda_online.Dtos.LoginDTO; // DTO con credenciales de inicio de sesion (email y password).
import com.tienda.tienda_online.Dtos.RegistroDTO; // DTO con datos para registrar un nuevo usuario.
import com.tienda.tienda_online.Entity.Usuarios; // Entidad JPA que representa la tabla de usuarios en la base de datos.
import com.tienda.tienda_online.Repository.UsuariosRepository; // Repositorio Spring Data para operaciones CRUD de usuarios.
import com.tienda.tienda_online.util.JwtUtil; // Utilitario para generar y validar tokens JWT.
import org.springframework.beans.factory.annotation.Autowired; // Inyeccion de dependencias via constructor.
import org.springframework.security.authentication.AuthenticationManager; // Gestiona la autenticacion de credenciales (email + password).
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken; // Token de autenticacion de Spring Security.
import org.springframework.security.core.userdetails.UserDetails; // Interfaz que representa al usuario autenticado en Spring Security.
import org.springframework.security.crypto.password.PasswordEncoder; // Codificador para hashear contraseñas con BCrypt.
import org.springframework.stereotype.Service; // Marca esta clase como servicio de logica de negocio de Spring.
import org.springframework.transaction.annotation.Transactional; // Maneja transacciones de base de datos.

/**
 * Servicio de autenticacion.
 * Maneja el inicio de sesion (login) y el registro de nuevos usuarios.
 * Genera y devuelve tokens JWT tras una autenticacion exitosa.
 */
@Service // Spring la instanciará y gestionará su ciclo de vida como bean de servicio.
public class AuthService {

    private final AuthenticationManager authenticationManager; // Valida las credenciales del usuario contra la base de datos.
    private final UsuarioDetailsServiceImpl usuarioDetailsService; // Carga los detalles del usuario para Spring Security.
    private final JwtUtil jwtUtil; // Genera y valida tokens JWT.
    private final UsuariosRepository usuariosRepository; // Acceso a datos de usuarios en la base de datos.
    private final PasswordEncoder passwordEncoder; // Hashea contraseñas antes de guardarlas (BCrypt).

    // Constructor: Spring inyecta automaticamente todas las dependencias necesarias.
    @Autowired
    public AuthService(
            AuthenticationManager authenticationManager,
            UsuarioDetailsServiceImpl usuarioDetailsService,
            JwtUtil jwtUtil,
            UsuariosRepository usuariosRepository,
            PasswordEncoder passwordEncoder) {
        this.authenticationManager = authenticationManager; // Asigna el manejador de autenticacion.
        this.usuarioDetailsService = usuarioDetailsService; // Asigna el servicio de detalles de usuario.
        this.jwtUtil = jwtUtil; // Asigna el utilitario JWT.
        this.usuariosRepository = usuariosRepository; // Asigna el repositorio de usuarios.
        this.passwordEncoder = passwordEncoder; // Asigna el codificador de contraseñas.
    }

    /**
     * Autentica a un usuario con su correo y contraseña.
     * Si las credenciales son validas, genera un token JWT y lo devuelve.
     *
     * @param dto DTO con el correo electronico y contraseña del usuario.
     * @return AuthResponseDTO con el token JWT y datos del usuario autenticado.
     * @throws RuntimeException Si las credenciales son incorrectas o el usuario no existe.
     */
    @Transactional(readOnly = true) // Solo lee datos de la base de datos (no modifica nada).
    public AuthResponseDTO login(LoginDTO dto) {
        // Valida que el DTO no sea nulo antes de intentar autenticar.
        if (dto == null) {
            throw new IllegalArgumentException("Los datos de inicio de sesion no pueden ser nulos.");
        }

        try {
            // Intenta autenticar usando el AuthenticationManager de Spring Security.
            // Compara el password enviado (texto plano) con el hash almacenado en la BD.
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(dto.getEmail(), dto.getPassword())
            );
        } catch (Exception e) {
            // Si falla la autenticacion (contraseña incorrecta o usuario no existe), lanza excepcion clara.
            throw new RuntimeException("Credenciales incorrectas. Verifique su correo electronico y contraseña.");
        }

        // Carga los detalles del usuario desde la base de datos (para obtener su nombre completo).
        UserDetails userDetails = usuarioDetailsService.loadUserByUsername(dto.getEmail());

        // Genera el token JWT con el correo del usuario como identificador (subject).
        String token = jwtUtil.generarToken(dto.getEmail());

        // Busca el usuario completo en la base de datos para obtener su nombre y otros datos.
        Usuarios usuario = usuariosRepository.findByEmailIgnoreCase(dto.getEmail())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado despues de autenticar."));

        // Devuelve la respuesta con el token, tipo Bearer, correo y nombre del usuario.
        return new AuthResponseDTO(token, "Bearer", usuario.getEmail(), usuario.getNombre());
    }

    /**
     * Registra un nuevo usuario en el sistema.
     * La contraseña se hashea con BCrypt antes de guardarla (nunca se guarda en texto plano).
     *
     * @param dto DTO con nombre, correo electronico y contraseña del nuevo usuario.
     * @return AuthResponseDTO con el token JWT generado para el nuevo usuario.
     * @throws RuntimeException Si el correo electronico ya esta registrado.
     */
    @Transactional // Escribe en la base de datos, por lo tanto requiere transaccion.
    public AuthResponseDTO registrar(RegistroDTO dto) {
        // Valida que el DTO no sea nulo antes de intentar registrar.
        if (dto == null) {
            throw new IllegalArgumentException("Los datos de registro no pueden ser nulos.");
        }

        // Verifica si el correo electronico ya esta registrado para evitar duplicados.
        if (usuariosRepository.existsByEmailIgnoreCase(dto.getEmail())) {
            throw new RuntimeException("El correo electronico ya esta registrado: " + dto.getEmail());
        }

        // Crea una nueva entidad de usuario con los datos del DTO.
        Usuarios usuario = new Usuarios();
        usuario.setNombre(dto.getNombre()); // Asigna el nombre completo.
        usuario.setEmail(dto.getEmail().toLowerCase()); // Estandariza el correo a minusculas.
        // Hashea la contraseña con BCrypt antes de guardarla (seguridad: nunca texto plano).
        usuario.setPasswordHash(passwordEncoder.encode(dto.getPassword()));
        usuario.setVerificado(false); // Por defecto el correo no esta verificado.
        usuario.setActivo(true); // Por defecto la cuenta esta activa.

        // Guarda el nuevo usuario en la base de datos y obtiene la entidad persistida (con ID generado).
        Usuarios usuarioGuardado = usuariosRepository.save(usuario);

        // Genera el token JWT para el nuevo usuario (inicia sesion automaticamente despues del registro).
        String token = jwtUtil.generarToken(usuarioGuardado.getEmail());

        // Devuelve la respuesta con el token, tipo Bearer, correo y nombre del usuario.
        return new AuthResponseDTO(token, "Bearer", usuarioGuardado.getEmail(), usuarioGuardado.getNombre());
    }
}
