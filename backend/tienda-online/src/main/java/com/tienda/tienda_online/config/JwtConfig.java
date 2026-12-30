package com.tienda.tienda_online.config; // Paquete que agrupa las clases de configuracion de la aplicacion.

import org.springframework.beans.factory.annotation.Value; // Importa @Value para inyectar valores desde application.properties.
import org.springframework.context.annotation.Configuration; // Importa @Configuration para marcar esta clase como configuracion de Spring.
import org.springframework.context.annotation.PropertySource; // Importa @PropertySource para indicar que lee propiedades de un archivo.

/**
 * Clase de configuracion de JWT.
 * Lee los valores de la clave secreta y el tiempo de expiracion desde application.properties.
 */
@Configuration // Indica a Spring que esta clase contiene configuracion de beans.
@PropertySource("classpath:application.properties") // Indica que lee las propiedades del archivo application.properties.
public class JwtConfig {

    @Value("${jwt.secret}") // Inyecta el valor de la propiedad "jwt.secret" desde application.properties.
    private String secret; // Clave secreta usada para firmar y validar los tokens JWT.

    @Value("${jwt.expiration}") // Inyecta el valor de la propiedad "jwt.expiration" desde application.properties.
    private long expiration; // Tiempo de expiracion del token en milisegundos (24 horas = 86400000 ms).

    // Getter: devuelve la clave secreta para firmar tokens.
    public String getSecret() {
        return secret;
    }

    // Setter: asigna la clave secreta.
    public void setSecret(String secret) {
        this.secret = secret;
    }

    // Getter: devuelve el tiempo de expiracion del token en milisegundos.
    public long getExpiration() {
        return expiration;
    }

    // Setter: asigna el tiempo de expiracion del token.
    public void setExpiration(long expiration) {
        this.expiration = expiration;
    }
}
