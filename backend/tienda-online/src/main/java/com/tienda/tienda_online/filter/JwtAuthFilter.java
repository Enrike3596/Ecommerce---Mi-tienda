package com.tienda.tienda_online.filter; // Paquete que agrupa los filtros de peticiones HTTP de la aplicacion.

import com.tienda.tienda_online.service.UsuarioDetailsServiceImpl; // Carga los detalles del usuario desde la base de datos.
import com.tienda.tienda_online.util.JwtUtil; // Utilitario para generar y validar tokens JWT.
import jakarta.servlet.FilterChain; // Permite continuar con la cadena de filtros despues de procesar.
import jakarta.servlet.ServletException; // Excepcion para errores del filtro de servlet.
import jakarta.servlet.http.HttpServletRequest; // Representa la peticion HTTP entrante del cliente.
import jakarta.servlet.http.HttpServletResponse; // Representa la respuesta HTTP saliente al cliente.
import org.springframework.beans.factory.annotation.Autowired; // Inyeccion de dependencias via constructor.
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken; // Objeto de autenticacion de Spring Security.
import org.springframework.security.core.context.SecurityContextHolder; // Almacena la autenticacion en el contexto de seguridad.
import org.springframework.security.core.userdetails.UserDetails; // Representa al usuario autenticado en Spring Security.
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource; // Guarda detalles adicionales (IP, sesion, etc.).
import org.springframework.stereotype.Component; // Marca esta clase como componente detectado automaticamente por Spring.
import org.springframework.web.filter.OncePerRequestFilter; // Filtro que se ejecuta una vez por cada peticion HTTP.
import java.io.IOException; // Excepcion para errores de entrada/salida.

/**
 * Filtro de autenticacion JWT.
 * Intercepta cada peticion HTTP, extrae el token del header Authorization,
 * lo valida y establece la autenticacion en el contexto de seguridad de Spring.
 * Si el token es invalido o expirado, la peticion continua sin autenticar
 * y el endpoint protegido devolvera 403/401.
 */
@Component // Spring la detectara automaticamente como un bean del contexto.
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil; // Utilitario para validar y extraer datos de tokens JWT.
    private final UsuarioDetailsServiceImpl usuarioDetailsService; // Carga detalles del usuario desde la BD.

    // Constructor: Spring inyecta automaticamente el utilitario JWT y el servicio de usuarios.
    @Autowired
    public JwtAuthFilter(JwtUtil jwtUtil, UsuarioDetailsServiceImpl usuarioDetailsService) {
        this.jwtUtil = jwtUtil; // Guarda el utilitario JWT para usarlo en el filtro.
        this.usuarioDetailsService = usuarioDetailsService; // Guarda el servicio de detalles de usuario.
    }

    /**
     * Metodo principal del filtro. Se ejecuta una vez por cada peticion HTTP entrante.
     * Extrae el token del header Authorization, lo valida y establece la autenticacion.
     *
     * @param request  Peticion HTTP entrante del cliente.
     * @param response Respuesta HTTP saliente al cliente.
     * @param filterChain Cadena de filtros para continuar con la siguiente etapa.
     * @throws ServletException Si ocurre un error en el filtro de servlet.
     * @throws IOException      Si ocurre un error de lectura/escritura HTTP.
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        // Lee el header "Authorization" de la peticion (ej. "Bearer eyJhbGciOiJIUzI1NiJ9...").
        final String header = request.getHeader("Authorization");
        final String jwt;   // Almacenara el token JWT extraído (sin el prefijo "Bearer ").
        final String username; // Almacenara el nombre de usuario extraído del token.

        // Si no hay header Authorization o no comienza con "Bearer ", no hay token para validar.
        // Continuamos con el siguiente filtro sin autenticar al usuario.
        if (header == null || !header.startsWith("Bearer ")) {
            filterChain.doFilter(request, response); // Continua con el siguiente filtro.
            return; // Sale del metodo, no hay nada mas que hacer.
        }

        // Extrae solo el token JWT quitando el prefijo "Bearer " (primeros 7 caracteres).
        jwt = header.substring(7);

        try {
            // Extrae el nombre de usuario (subject) contenido en el token JWT.
            username = jwtUtil.extraerUsername(jwt);

            // Si se obtuvo un nombre de usuario y aun no hay autenticacion en el contexto de seguridad:
            if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                // Carga los detalles del usuario desde la base de datos usando el nombre de usuario (email).
                UserDetails userDetails = this.usuarioDetailsService.loadUserByUsername(username);

                // Valida que el token sea correcto para ese usuario (firma valida y no expirado).
                if (jwtUtil.validarToken(jwt, username)) {
                    // Crea un objeto de autenticacion de Spring Security con el usuario y sus permisos.
                    UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                            userDetails, // Informacion del usuario autenticado.
                            null,        // Credenciales (no se necesita el password aqui, ya fue validado).
                            userDetails.getAuthorities() // Roles y permisos del usuario (ej. ROLE_CLIENTE).
                    );
                    // Guarda detalles adicionales de la peticion (direccion IP, etc.).
                    authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    // Guarda la autenticacion en el contexto de seguridad de Spring.
                    // Esto permite que los endpoints sepan quien esta logueado al procesar la peticion.
                    SecurityContextHolder.getContext().setAuthentication(authToken);
                }
            }
        } catch (Exception e) {
            // Si hay algun error validando el token (firma invalida, token expirado, mal formado),
            // se ignora la excepcion y se continua sin autenticar.
            // El endpoint protegido manejara la falta de autenticacion devolviendo 403/401.
            // No se lanza excepcion para no interrumpir el flujo normal de la peticion.
        }

        // Continua con la cadena de filtros (siguiente filtro o el controlador correspondiente).
        filterChain.doFilter(request, response);
    }
}
