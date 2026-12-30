package com.tienda.tienda_online.util; // Paquete que agrupa clases utilitarias de la aplicacion.

import com.tienda.tienda_online.config.JwtConfig; // Importa la configuracion de JWT (clave secreta y expiracion).
import io.jsonwebtoken.Claims; // Importa Claims para representar el cuerpo (payload) del token JWT.
import io.jsonwebtoken.Jwts; // Importa Jwts, la clase principal para construir y analizar tokens JWT.
import io.jsonwebtoken.security.Keys; // Importa Keys para crear claves criptograficamente seguras desde un string.
import org.springframework.beans.factory.annotation.Autowired; // Importa @Autowired para inyectar dependencias.
import org.springframework.stereotype.Component; // Importa @Component para marcar esta clase como componente de Spring.
import java.util.Date; // Importa Date para manejar fechas de creacion y expiracion del token.

/**
 * Clase utilitaria para generar y validar tokens JWT.
 * Encapsula toda la logica de creacion, extraccion y validacion de tokens.
 */
@Component // Marca esta clase como componente de Spring para que pueda ser inyectada en otras clases.
public class JwtUtil {

    private final JwtConfig jwtConfig; // Referencia a la configuracion de JWT (clave secreta y tiempo de expiracion).

    // Constructor que recibe la configuracion de JWT; Spring la inyecta automaticamente.
    @Autowired
    public JwtUtil(JwtConfig jwtConfig) {
        this.jwtConfig = jwtConfig; // Guarda la configuracion para usarla en los metodos de generacion y validacion.
    }

    /**
     * Genera un token JWT para un usuario autenticado.
     * El token incluye el nombre de usuario como subject y expira en 24 horas.
     *
     * @param username Nombre de usuario (email) que se codifica en el token.
     * @return String con el token JWT generado y firmado.
     */
    public String generarToken(String username) {
        Date ahora = new Date(); // Fecha y hora actual (momento de creacion del token).
        Date expiracion = new Date(ahora.getTime() + jwtConfig.getExpiration()); // Fecha de expiracion: ahora + 24 horas.

        // Construye el token JWT con los siguientes elementos:
        return Jwts.builder() // Inicia el constructor de JWT.
                .setSubject(username) // Establece el "subject" (asunto) del token con el nombre de usuario.
                .setIssuedAt(ahora) // Establece la fecha de emision del token (ahora).
                .setExpiration(expiracion) // Establece la fecha de expiracion del token (en 24 horas).
                .signWith(Keys.hmacShaKeyFor(jwtConfig.getSecret().getBytes())) // Firma el token usando la clave secreta con algoritmo HMAC-SHA (por defecto HS256 en jjwt 0.12.3).
                .compact(); // Compacta el token en un string listo para ser enviado al cliente.
    }

    /**
     * Extrae el nombre de usuario (subject) de un token JWT.
     *
     * @param token Token JWT del cual extraer el username.
     * @return String con el nombre de usuario contenido en el token.
     */
    public String extraerUsername(String token) {
        return extraerClaim(token, Claims::getSubject); // Extrae el "subject" del token (que es el username).
    }

    /**
     * Extrae un claim (dato) especifico del token JWT.
     *
     * @param token Token JWT del cual extraer el dato.
     * @param claimsResolver Funcion que extrae el dato deseado de los Claims.
     * @return El valor del claim extraído.
     */
    public <T> T extraerClaim(String token, java.util.function.Function<Claims, T> claimsResolver) {
        final Claims claims = extraerTodasLasClaims(token); // Obtiene todos los claims del token.
        return claimsResolver.apply(claims); // Aplica la funcion para extraer el dato específico.
    }

    /**
     * Extrae todos los claims (cuerpo) de un token JWT.
     *
     * @param token Token JWT del cual extraer los claims.
     * @return Claims con todos los datos del token.
     */
    private Claims extraerTodasLasClaims(String token) {
        return Jwts.parser() // Inicia el analizador de JWT (API moderna de jjwt 0.12.3).
                .verifyWith(Keys.hmacShaKeyFor(jwtConfig.getSecret().getBytes())) // Configura la clave para validar la firma.
                .build() // Construye el analizador.
                .parseSignedClaims(token) // Analiza y valida el token JWT firmado.
                .getPayload(); // Obtiene el cuerpo (claims/payload) del token.
    }

    /**
     * Valida si un token JWT es valido para un usuario dado.
     * Un token es valido si: el username coincide y el token no ha expirado.
     *
     * @param token Token JWT a validar.
     * @param username Nombre de usuario esperado en el token.
     * @return true si el token es valido, false en caso contrario.
     */
    public boolean validarToken(String token, String username) {
        final String usernameExtraido = extraerUsername(token); // Extrae el username del token.
        return (usernameExtraido.equals(username) && !estaExpirado(token)); // Es valido si el username coincide y no esta expirado.
    }

    /**
     * Verifica si un token JWT ha expirado.
     *
     * @param token Token JWT a verificar.
     * @return true si el token ya expiró, false si aún es válido.
     */
    private boolean estaExpirado(String token) {
        return extraerExpiracion(token).before(new Date()); // Compara la fecha de expiracion con la fecha actual.
    }

    /**
     * Extrae la fecha de expiracion de un token JWT.
     *
     * @param token Token JWT del cual extraer la fecha de expiracion.
     * @return Date con la fecha de expiracion del token.
     */
    private Date extraerExpiracion(String token) {
        return extraerClaim(token, Claims::getExpiration); // Extrae el claim de expiracion.
    }
}
