package com.tienda.tienda_online.config; // Paquete que agrupa las clases de configuracion de la aplicacion.

import com.tienda.tienda_online.filter.JwtAuthFilter; // Filtro que valida tokens JWT en cada peticion HTTP.
import org.springframework.beans.factory.annotation.Autowired; // Inyeccion de dependencias via constructor.
import org.springframework.context.annotation.Bean; // Define beans que Spring gestionara.
import org.springframework.context.annotation.Configuration; // Marca esta clase como configuracion de Spring.
import org.springframework.security.authentication.AuthenticationManager; // Gestiona la autenticacion de la aplicacion.
import org.springframework.security.authentication.AuthenticationProvider; // Provee autenticacion personalizada contra la BD.
import org.springframework.security.authentication.dao.DaoAuthenticationProvider; // Autentica usuarios usando UserDetailsService y PasswordEncoder.
import org.springframework.security.config.annotation.web.builders.HttpSecurity; // Configura reglas de acceso a URLs HTTP.
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity; // Habilita la seguridad web de Spring.
import org.springframework.security.config.http.SessionCreationPolicy; // Define si se usan sesiones o no (STATELESS para JWT).
import org.springframework.security.core.userdetails.UserDetailsService; // Carga detalles de usuarios para Spring Security.
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder; // Algoritmo seguro para hashear contraseñas.
import org.springframework.security.crypto.password.PasswordEncoder; // Interfaz para codificar y comparar contraseñas.
import org.springframework.security.web.SecurityFilterChain; // Cadena de filtros de seguridad que procesa cada peticion.
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter; // Filtro estandar de Spring que reemplazamos con el nuestro.

/**
 * Configuracion principal de Spring Security.
 * Define que endpoints son publicos, cuales requieren autenticacion,
 * como se hashean las contrasenias y donde se inserta el filtro JWT.
 */
@Configuration // Spring procesara esta clase para configurar beans de seguridad.
@EnableWebSecurity // Activa la seguridad web de Spring en la aplicacion.
public class SecurityConfig {

    private final JwtAuthFilter jwtAuthFilter; // Filtro JWT que se insertara en la cadena de seguridad.
    private final UserDetailsService userDetailsService; // Servicio para cargar detalles de usuarios desde la BD.

    // Constructor: Spring inyecta automaticamente el filtro JWT y el servicio de usuarios.
    @Autowired
    public SecurityConfig(JwtAuthFilter jwtAuthFilter, UserDetailsService userDetailsService) {
        this.jwtAuthFilter = jwtAuthFilter; // Asigna el filtro JWT.
        this.userDetailsService = userDetailsService; // Asigna el servicio de detalles de usuario.
    }

    /**
     * Crea el bean codificador de contrasenias.
     * BCrypt hashea las contrasenias antes de guardarlas en la base de datos (nunca texto plano).
     *
     * @return Instancia de BCryptPasswordEncoder lista para usar.
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(); // Crea codificador con algoritmo BCrypt (seguro y estandar).
    }

    /**
     * Crea el proveedor de autenticacion (DaoAuthenticationProvider).
     * Conecta el UserDetailsService (para buscar usuarios) y el PasswordEncoder (para comparar contrasenias).
     *
     * @return DaoAuthenticationProvider configurado y listo para autenticar.
     */
    @Bean
    public AuthenticationProvider authenticationProvider() {
        // Crea el proveedor pasandole el servicio que carga usuarios desde la base de datos.
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userDetailsService);
        // Asigna el codificador BCrypt para comparar la contrasenia enviada con el hash almacenado.
        provider.setPasswordEncoder(passwordEncoder());
        return provider; // Devuelve el proveedor totalmente configurado.
    }

    /**
     * Crea el AuthenticationManager que coordina la autenticacion de la aplicacion.
     * Se obtiene de la configuracion de Spring Security que ya tiene nuestro UserDetailsService y PasswordEncoder.
     *
     * @param authenticationConfiguration Configuracion de autenticacion de Spring Security.
     * @return AuthenticationManager configurado.
     * @throws Exception Si ocurre un error al obtener el manejador.
     */
    @Bean
    public AuthenticationManager authenticationManager(
            org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration
                    authenticationConfiguration) throws Exception {
        return authenticationConfiguration.getAuthenticationManager(); // Devuelve el manejador de autenticacion de Spring.
    }

    /**
     * Configura la cadena de filtros de seguridad (SecurityFilterChain).
     * Define que URLs son publicas, cuales requieren autenticacion y desactiva sesiones (stateless con JWT).
     *
     * @param http Objeto HttpSecurity para configurar reglas de seguridad HTTP.
     * @return SecurityFilterChain construida y lista para usar.
     * @throws Exception Si ocurre un error durante la configuracion.
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                // Desactiva CSRF porque es una API REST stateless (usa JWT en lugar de sesiones de servidor).
                .csrf(csrf -> csrf.disable())

                // Configura manejo de sesiones: no se crea sesion en el servidor (stateless, el cliente lleva el token JWT).
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS) // No se almacenan sesiones en el servidor.
                )

                // Define reglas de autorizacion para cada endpoint.
                .authorizeHttpRequests(auth -> auth
                        // --- Endpoints PUBLICOS (no requieren autenticacion) ---
                        .requestMatchers("/api/auth/**").permitAll() // Login y registro son abiertos a todos.
                        .requestMatchers("/api/productos/activos").permitAll() // Listar productos activos es publico.
                        .requestMatchers("/api/productos/destacados").permitAll() // Productos destacados es publico.
                        .requestMatchers("/api/productos/nuevos").permitAll() // Productos nuevos es publico.
                        .requestMatchers("/api/productos/categoria/**").permitAll() // Productos por categoria es publico.
                        .requestMatchers("/api/productos/{id}").permitAll() // Ver un producto individual es publico.
                        .requestMatchers("/api/producto-colores/producto/**").permitAll() // Colores de un producto es publico.
                        .requestMatchers("/api/productos-tallas/producto/**").permitAll() // Tallas de un producto es publico.
                        .requestMatchers("/api/producto-inventario/disponibles/**").permitAll() // Inventario disponible es publico.
                        .requestMatchers("/api/producto-imagenes/producto/**").permitAll() // Imagenes de un producto es publico.
                        .requestMatchers("/api/producto-imagenes/principal/**").permitAll() // Imagen principal es publico.
                        .requestMatchers("/api/resenas/producto/**").permitAll() // Reseñas de un producto es publico.
                        .requestMatchers("/api/categorias/activas").permitAll() // Categorias activas es publico.
                        .requestMatchers("/api/categorias/**").permitAll() // Todas las categorias son publicas.
                        .requestMatchers("/api/productos/**").permitAll() // Lectura de productos es publica.

                        // --- Endpoints PROTEGIDOS (requieren JWT valido) ---
                        // Cualquier otra peticion que no coincida con las anteriores requiere autenticacion.
                        .anyRequest().authenticated()
                )

                // Registra nuestro proveedor de autenticacion personalizado (BCrypt + UserDetailsService).
                .authenticationProvider(authenticationProvider())

                // Inserta el filtro JWT ANTES del filtro estandar de Spring Security.
                // Así, nuestro filtro valida el token antes de que Spring intente autenticar.
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build(); // Construye y devuelve la cadena de filtros de seguridad final.
    }
}
