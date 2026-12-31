# Tienda Online — Backend

API REST de comercio electrónico para la tienda **MAREA Atelier**, construida con **Java 21** y **Spring Boot 4.2.1**. Gestiona autenticación con JWT, usuarios y roles, catálogo de productos (categorías, tallas, colores, inventario e imágenes), reseñas, pedidos, ítems de pedido, pagos y configuración del negocio.

La aplicación es **stateless**: no usa sesiones de servidor; la autenticación se realiza mediante un token JWT enviado en el encabezado `Authorization: Bearer <token>`.

---

## Tecnologías

| Tecnología | Uso |
| --- | --- |
| Java 21 | Lenguaje y versión de compilación |
| Spring Boot 4.2.1 | Framework principal |
| Spring Web MVC | API REST, Tomcat embebido en el puerto `8080` |
| Spring Data JPA + Hibernate | Persistencia y acceso a datos |
| Spring Security | Autenticación y autorización |
| JJWT `0.12.3` | Generación y validación de tokens JWT |
| PostgreSQL | Base de datos relacional |
| Bean Validation (`jakarta.validation`) | Validación de DTOs de entrada |
| BCrypt | Hash seguro de contraseñas |
| Lombok | Reducción de código repetitivo (opcional) |
| Maven Wrapper (`mvnw`) | Construcción del proyecto |

---

## Requisitos previos

- **JDK 21**
- **PostgreSQL** en ejecución
- No es necesario instalar Maven: el proyecto incluye el wrapper `mvnw` / `mvnw.cmd`.

---

## Configuración

La configuración se encuentra en `src/main/resources/application.properties`.

### Base de datos

| Propiedad | Descripción |
| --- | --- |
| `spring.datasource.url` | URL JDBC de PostgreSQL (base de datos `Mi Tienda`) |
| `spring.datasource.username` | Usuario de la base de datos |
| `spring.datasource.password` | Contraseña del usuario |
| `spring.datasource.driver-class-name` | Driver `org.postgresql.Driver` |
| `spring.jpa.hibernate.ddl-auto` | `update`: crea/actualiza tablas automáticamente |
| `spring.jpa.show-sql` | Muestra las consultas SQL en consola |

La base de datos configurada por defecto se llama `Mi Tienda` (incluye espacio, debe escaparse entre comillas):

```sql
CREATE DATABASE "Mi Tienda";
```

Al iniciar la aplicación, Hibernate crea o actualiza las tablas a partir de las entidades JPA.

### JWT

| Propiedad | Descripción |
| --- | --- |
| `jwt.secret` | Clave secreta para firmar los tokens (mínimo 32 caracteres para HS256) |
| `jwt.expiration` | Tiempo de expiración del token en milisegundos (`86400000` = 24 horas) |

### Servidor

| Propiedad | Valor por defecto |
| --- | --- |
| `server.port` | `8080` |
| `spring.application.name` | `tienda-online` |

> **Importante para producción:** cambia las credenciales de la base de datos y `jwt.secret` por valores seguros, y gestiónalos mediante variables de entorno o un archivo de perfil externo en lugar de dejarlos fijos en el repositorio.

---

## Ejecución

### Desde la raíz del backend

```bash
# Linux / macOS
./mvnw spring-boot:run

# Windows (PowerShell / CMD)
mvnw.cmd spring-boot:run
```

La API queda disponible en `http://localhost:8080`.

### Compilar y ejecutar el JAR

```bash
./mvnw clean package
java -jar target/tienda-online-0.0.1-SNAPSHOT.jar
```

En Windows usa `mvnw.cmd` en lugar de `./mvnw`.

### Pruebas

```bash
./mvnw test
```

El proyecto incluye la prueba base de carga de contexto en `src/test/java/com/tienda/tienda_online/TiendaOnlineApplicationTests.java`.

---

## Estructura del proyecto

```text
backend/tienda-online/
├── pom.xml
├── mvnw
├── mvnw.cmd
├── .mvn/
│   └── wrapper/
├── .vscode/
│   └── settings.json
└── src/
    ├── main/
    │   ├── java/com/tienda/tienda_online/
    │   │   ├── TiendaOnlineApplication.java   # Clase principal / punto de arranque
    │   │   ├── config/
    │   │   │   ├── JwtConfig.java             # Lectura de jwt.secret y jwt.expiration
    │   │   │   └── SecurityConfig.java        # Reglas de seguridad, PasswordEncoder y filtros
    │   │   ├── filter/
    │   │   │   └── JwtAuthFilter.java         # Filtro que valida el JWT en cada petición
    │   │   ├── util/
    │   │   │   └── JwtUtil.java               # Generar, firmar, parsear y validar tokens JWT
    │   │   ├── Dtos/                          # Objetos de transferencia de datos (17 DTOs)
    │   │   ├── Entity/                        # Entidades JPA que mapean las tablas (14 entidades)
    │   │   ├── Repository/                    # Interfaces Spring Data JPA (14 repositorios)
    │   │   ├── Service/                       # Lógica de negocio y conversión DTO ↔ entidad (16 servicios)
    │   │   └── RestController/                # Controladores REST que exponen los endpoints (15)
    │   └── resources/
    │       ├── application.properties         # Configuración de servidor, BD y JWT
    │       └── META-INF/
    │           └── additional-spring-configuration-metadata.json
    └── test/
        └── java/com/tienda/tienda_online/
            └── TiendaOnlineApplicationTests.java
```

### Descripción de capas

#### `config/` — Configuración

- **`JwtConfig`**: inyecta `jwt.secret` y `jwt.expiration` desde `application.properties` mediante `@Value` y expone sus getters.
- **`SecurityConfig`**: define los beans `PasswordEncoder` (BCrypt), `AuthenticationProvider` (`DaoAuthenticationProvider`), `AuthenticationManager` y `SecurityFilterChain`. Configura CSRF desactivado, sesiones `STATELESS`, rutas públicas y el orden de los filtros, insertando `JwtAuthFilter` antes de `UsernamePasswordAuthenticationFilter`.

#### `filter/` — Filtro JWT

- **`JwtAuthFilter`** (extiende `OncePerRequestFilter`): lee el header `Authorization`, extrae el token con prefijo `Bearer `, obtiene el username, valida el token y carga el usuario mediante `UsuarioDetailsServiceImpl`. Si es válido, registra la autenticación en `SecurityContextHolder`. Si falta el token o es inválido, deja pasar la petición sin autenticar (los endpoints protegidos responderán con error de autorización).

#### `util/` — Utilidades

- **`JwtUtil`**: construye el token con `Jwts.builder()`, usando el `subject` (email del usuario), fecha de emisión y expiración, y lo firma con HMAC-SHA derivado de `jwt.secret`. También extrae `claims` y valida firma/expiración con `Jwts.parser()`.

#### `Dtos/` — DTOs

Objetos de entrada/salida de la API. Los controladores reciben y devuelven DTOs, nunca entidades JPA directamente. Los servicios realizan la conversión entre DTO y entidad.

| DTO | Campos principales |
| --- | --- |
| `AuthResponseDTO` | `token`, `tipo`, `email`, `nombre` |
| `LoginDTO` | `email`, `password` (validados) |
| `RegistroDTO` | `nombre`, `email`, `password` (validados) |
| `CategoriasDTO` | `id`, `nombre`, `slug`, `activa`, fechas de creación/actualización |
| `ProductosDTO` | `id`, `categoriaId`, `nombre`, `precio`, `precioReferencia`, `descripcion`, `material`, `detalles[]`, `rating`, `totalResenas`, `esNuevo`, `destacado`, `badge`, `activo`, fechas |
| `Productos_ImagenesDTO` | `id`, `productoId`, `url`, `orden`, `esPrincipal` |
| `Productos_TallasDTO` | `id`, `productoId`, `talla`, `orden` |
| `Producto_ColoresDTO` | `id`, `productoId`, `nombre`, `codigoHex`, `orden` |
| `Productos_InventarioDTO` | `id`, `productoId`, `tallaId`, `colorId`, `stock`, `disponible` |
| `ResenasDTO` | `id`, `productoId`, `usuarioId`, `nombre`, `ubicacion`, `calificacion`, `comentario`, `verificada`, `creadoEn` |
| `PedidosDTO` | `id`, `referencia`, `usuarioId`, datos del cliente (`nombreCliente`, `email`, `telefono`, `direccion`, `metodoPago`), totales (`subtotal`, `descuento`, `envio`, `total`), `estado`, `creadoEn` |
| `Pedidos_ItemDTO` | `id`, `pedidoId`, `productoId`, `inventarioId`, `nombreProducto`, `talla`, `color`, `precioUnitario`, `cantidad`, `subtotalItem` |
| `PagosDTO` | `id`, `pedidoId`, `referenciaExterna`, `metodo`, `monto`, `estado`, fechas |
| `RolesDTO` | `id`, `nombre`, `descripcion` |
| `UsuariosDTO` | `id`, `nombre`, `email`, `password` (solo entrada), `verificado`, `activo`, fechas |
| `Usuarios_RolesDTO` | `usuarioId`, `rolId` |
| `Configuracion_NegocioDTO` | `id`, `descuentoPorcentaje`, `umbralDescuento`, `costoEnvio`, `cantidadMaximaItem`, `actualizadoEn` |

#### `Entity/` — Modelo de datos

Entidades JPA mapeadas a tablas de PostgreSQL:

| Entidad | Tabla | Descripción |
| --- | --- | --- |
| `Categorias` | `categorias` | Categorías del catálogo (ID `String`, slug único, activa) |
| `Productos` | `productos` | Productos (ID `String`, precio, precio de referencia, rating, destacado, nuevo, activo) |
| `Productos_Imagenes` | `producto_imagenes` | Imágenes por producto, con orden e indicador de imagen principal |
| `Productos_Tallas` | `producto_tallas` | Tallas disponibles por producto |
| `Producto_Colores` | `producto_colores` | Colores por producto con código hexadecimal |
| `Productos_Inventario` | `producto_inventario` | Stock por combinación producto + talla + color |
| `Resenas` | `reseñas` | Reseñas de productos con calificación, comentario y estado de verificación |
| `Usuarios` | `usuarios` | Usuarios registrados (email único, hash de contraseña, activo, verificado) |
| `Roles` | `roles` | Roles del sistema (nombre único) |
| `Usuarios_Roles` | `usuario_roles` | Tabla intermedia usuario-rol con clave compuesta (`usuarioId`, `rolId`) |
| `Pedidos` | `pedidos` | Pedidos con referencia única, datos de cliente/envío, totales y estado |
| `Pedidos_Item` | `pedido_items` | Líneas de cada pedido con producto, variante, precio y cantidad |
| `Pagos` | `pagos` | Pagos asociados a un pedido (método, monto, estado, referencia externa) |
| `Configuracion_Negocio` | `configuracion_negocio` | Configuración única (singleton, `id = 1`): descuento, umbral, costo de envío y máximo por ítem |

**Relaciones principales:**

- `Productos` pertenece a una `Categorias` y tiene imágenes, tallas, colores, inventario, reseñas e ítems de pedido.
- `Productos_Inventario` relaciona `Productos` + `Productos_Tallas` + `Producto_Colores` y controla el stock disponible.
- `Usuarios` se relaciona con `Roles` a través de `Usuarios_Roles` (muchos a muchos).
- `Pedidos` pertenece opcionalmente a un `Usuarios`, contiene varios `Pedidos_Item` y se asocia con `Pagos`.
- `Configuracion_Negocio` es un registro único (`id = 1`).

#### `Repository/` — Acceso a datos

Un repositorio por entidad que extiende `JpaRepository` (14 en total):

`CategoriasRepository`, `Configuracion_NegocioRepository`, `PagosRepository`, `PedidosRepository`, `Pedidos_ItemRepository`, `ProductosRepository`, `Productos_ImagenesRepository`, `Productos_InventarioRepository`, `Productos_TallasRepository`, `Producto_ColoresRepository`, `ResenasRepository`, `RolesRepository`, `UsuariosRepository`, `Usuarios_RolesRepository`.

Incluyen consultas derivadas y personalizadas, por ejemplo:

- `UsuariosRepository`: búsqueda por email ignorando mayúsculas (`findByEmailIgnoreCase`, `existsByEmailIgnoreCase`).
- `ProductosRepository`: productos activos, destacados, nuevos y por categoría.
- `PedidosRepository`: búsqueda por referencia, usuario y estado.
- `PagosRepository`: búsqueda por pedido y estado.
- `Productos_InventarioRepository`: búsqueda por combinación producto/talla/color y variantes disponibles.
- `ResenasRepository`: reseñas por producto, verificadas y conteo.

#### `Service/` — Lógica de negocio

Un servicio por módulo más los servicios de seguridad/autenticación:

| Servicio | Responsabilidad |
| --- | --- |
| `AuthService` | Registro e inicio de sesión; autentica con `AuthenticationManager`, hashea contraseñas con BCrypt y genera el JWT |
| `UsuarioDetailsServiceImpl` | Implementación de `UserDetailsService`: carga el usuario por email desde la BD para Spring Security |
| `UsuariosService` | CRUD de usuarios; hashea contraseñas al crear o actualizar y no expone el hash en los DTOs |
| `RolesService` | CRUD de roles |
| `Usuarios_RolesService` | Asignación y consulta de roles por usuario |
| `CategoriasService` | CRUD de categorías y listado de activas |
| `ProductosService` | CRUD y consultas de catálogo (activos, destacados, nuevos, por categoría) |
| `Productos_ImagenesService` | CRUD de imágenes y consulta de imagen principal |
| `Productos_TallasService` | CRUD de tallas por producto |
| `Producto_ColoresService` | CRUD de colores por producto |
| `Productos_InventarioService` | CRUD de inventario y consultas de variantes/disponibilidad |
| `ResenasService` | CRUD de reseñas, listado por producto y conteo |
| `PedidosService` | CRUD de pedidos y consultas por referencia, usuario y estado |
| `Pedidos_ItemService` | CRUD de ítems de pedido y consultas por pedido/producto |
| `PagosService` | CRUD de pagos y consultas por pedido/estado |
| `Configuracion_NegocioService` | Obtener y guardar la configuración única del negocio |

Los servicios convierten entidades a DTOs y viceversa, y lanzan excepciones (`RuntimeException`) cuando un recurso no existe o una validación de negocio falla.

#### `RestController/` — API REST

Controladores que exponen los endpoints y delegan la lógica en los servicios. Devuelven `ResponseEntity` con códigos HTTP adecuados (200, 201, 204, 400, 404, etc.).

---

## Arquitectura y flujo de una petición

```text
Cliente HTTP
    │
    ▼
JwtAuthFilter (valida Bearer token si existe)
    │
    ▼
SecurityFilterChain (reglas de acceso por ruta)
    │
    ▼
RestController (@RestController)
    │  DTO de entrada (@Valid @RequestBody)
    ▼
Service (lógica de negocio + conversión DTO ↔ entidad)
    │
    ▼
Repository (Spring Data JPA)
    │
    ▼
PostgreSQL
```

Las respuestas se serializan a JSON a partir de los DTOs de salida. Las rutas no coincidentes con las reglas públicas requieren un JWT válido.

---

## API REST

Todas las rutas tienen el prefijo `/api`.

### Autenticación (pública)

#### `POST /api/auth/register`

Registra un usuario, hashea la contraseña con BCrypt y devuelve un token JWT.

```json
{
  "nombre": "Juan Pérez",
  "email": "juan@correo.com",
  "password": "contrasena123"
}
```

Respuesta `201 Created`:

```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "tipo": "Bearer",
  "email": "juan@correo.com",
  "nombre": "Juan Pérez"
}
```

Validaciones: `nombre` obligatorio (máx. 150), `email` obligatorio y válido (máx. 200), `password` obligatorio (8–100 caracteres).

#### `POST /api/auth/login`

Autentica al usuario y devuelve el token JWT.

```json
{
  "email": "juan@correo.com",
  "password": "contrasena123"
}
```

Respuesta `200 OK`: mismo formato `AuthResponseDTO`.

Para endpoints protegidos, envía el token:

```http
Authorization: Bearer eyJhbGciOiJIUzI1NiJ9...
```

### Módulos y endpoints

| Módulo | Ruta base | Endpoints principales |
| --- | --- | --- |
| Autenticación | `/api/auth` | `POST /login`, `POST /register` |
| Categorías | `/api/categorias` | `GET /`, `GET /activas`, `GET /{id}`, `GET /slug/{slug}`, `POST /`, `PUT /{id}`, `DELETE /{id}` |
| Productos | `/api/productos` | `GET /`, `GET /activos`, `GET /destacados`, `GET /nuevos`, `GET /categoria/{categoriaId}`, `GET /{id}`, `POST /`, `PUT /{id}`, `DELETE /{id}` |
| Imágenes de producto | `/api/producto-imagenes` | `GET /`, `GET /{id}`, `GET /producto/{productoId}`, `GET /principal/{productoId}`, `POST /`, `PUT /{id}`, `DELETE /{id}` |
| Tallas de producto | `/api/productos-tallas` | `GET /`, `GET /{id}`, `GET /producto/{productoId}`, `GET /buscar?productoId=&talla=`, `POST /`, `PUT /{id}`, `DELETE /{id}` |
| Colores de producto | `/api/producto-colores` | `GET /`, `GET /{id}`, `GET /producto/{productoId}`, `POST /`, `PUT /{id}`, `DELETE /{id}` |
| Inventario | `/api/producto-inventario` | `GET /`, `GET /{id}`, `GET /variante?productoId=&tallaId=&colorId=`, `GET /disponibles/{productoId}`, `POST /`, `PUT /{id}`, `DELETE /{id}` |
| Reseñas | `/api/resenas` | `GET /`, `GET /{id}`, `GET /producto/{productoId}`, `GET /verificadas/{productoId}`, `GET /contar/{productoId}`, `POST /`, `PUT /{id}`, `DELETE /{id}` |
| Usuarios | `/api/usuarios` | `GET /`, `GET /{id}`, `GET /email?email=`, `POST /`, `PUT /{id}`, `DELETE /{id}`, `PATCH /{id}/desactivar` |
| Roles | `/api/roles` | `GET /`, `GET /{id}`, `GET /nombre?nombre=`, `POST /`, `PUT /{id}`, `DELETE /{id}` |
| Usuarios-Roles | `/api/usuarios-roles` | `GET /`, `GET /{usuarioId}/{rolId}`, `GET /usuario/{usuarioId}`, `GET /rol/{rolId}`, `POST /`, `DELETE /{usuarioId}/{rolId}` |
| Pedidos | `/api/pedidos` | `GET /`, `GET /{id}`, `GET /referencia/{referencia}`, `GET /usuario/{usuarioId}`, `GET /estado/{estado}`, `POST /`, `PUT /{id}`, `DELETE /{id}` |
| Ítems de pedido | `/api/pedido-items` | `GET /`, `GET /{id}`, `GET /pedido/{pedidoId}`, `GET /producto/{productoId}`, `POST /`, `PUT /{id}`, `DELETE /{id}` |
| Pagos | `/api/pagos` | `GET /`, `GET /{id}`, `GET /pedido/{pedidoId}`, `GET /estado/{estado}`, `POST /`, `PUT /{id}`, `DELETE /{id}` |
| Configuración del negocio | `/api/configuracion-negocio` | `GET /`, `POST /` |

---

## Seguridad

Reglas configuradas en `SecurityConfig`:

- **Sesiones**: `STATELESS` (sin sesión HTTP).
- **CSRF**: deshabilitado por ser API REST con JWT.
- **Contraseñas**: hasheadas con BCrypt antes de guardarse; el hash nunca se devuelve en los DTOs.
- **JWT**: firmado con HMAC-SHA; contiene el email como `subject` y expira según `jwt.expiration`.

### Rutas públicas (sin token)

- `/api/auth/**` (login y registro)
- `/api/productos/**` (incluye `activos`, `destacados`, `nuevos`, `categoria/**`, `{id}` y el resto bajo esa ruta)
- `/api/categorias/**` (incluye `activas`)
- `/api/producto-colores/producto/**`
- `/api/productos-tallas/producto/**`
- `/api/producto-inventario/disponibles/**`
- `/api/producto-imagenes/producto/**`
- `/api/producto-imagenes/principal/**`
- `/api/resenas/producto/**`

Cualquier otra ruta requiere un JWT válido (`anyRequest().authenticated()`).

---

## Notas

- Los precios y montos se manejan como `Long` (unidad mínima de moneda, COP), y los porcentajes como `BigDecimal`.
- Los identificadores de categorías y productos son `String`; el resto usa `Long` autoincremental.
- El archivo `additional-spring-configuration-metadata.json` declara las propiedades personalizadas `jwt.secret` y `jwt.expiration` para que el IDE las reconozca y autocomplete.
- El frontend del proyecto se documenta en `frontend/README.md`.
