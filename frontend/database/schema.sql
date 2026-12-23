-- ============================================================================
-- ESQUEMA DE BASE DE DATOS PROPUESTO — MAREA ATELIER (Backend futuro)
-- Alineado con el frontend Angular 22 (src/app/core/models/product.model.ts)
-- Base de datos sugerida: PostgreSQL o MySQL 8+
-- ============================================================================
-- NOTA: Este archivo es solo el diseño de tablas. No forma parte del build del
-- frontend Angular ni se ejecuta en el navegador. Debe migrarse al módulo
-- backend (Java/Spring Boot) cuando se cree, por ejemplo en
-- backend/src/main/resources/db/migration/ (Flyway/Liquibase) o schema.sql.
-- ============================================================================

-- ----------------------------------------------------------------------------
-- Tabla: categorias
-- ¿Por qué? El frontend define Category { id, label } y filtra el catálogo por
-- categoría (mujer, hombre, abrigos, calzado, accesorios). El valor 'todos' es
-- solo un filtro de UI, no una categoría real de BD.
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS categorias (
    id            VARCHAR(40) PRIMARY KEY,   -- 'mujer', 'hombre', etc. (align con CategoryId del front)
    nombre        VARCHAR(100) NOT NULL,     -- 'Mujer', 'Hombre'...
    slug          VARCHAR(100) NOT NULL UNIQUE, -- para URLs amigables
    activa        BOOLEAN NOT NULL DEFAULT TRUE,
    creado_en     TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    actualizado_en TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- ----------------------------------------------------------------------------
-- Tabla: productos
-- ¿Por qué? Representa el modelo Product del frontend. Aquí guardamos los
-- campos escalares: id, nombre, categoría, precio, precio_referencia,
-- descripción, material, rating, reseñas y banderas (badge, es_nuevo,
-- destacado). Los arreglos (imágenes, colores, tallas, detalles) se
-- normalizan en tablas hijas para evitar duplicidad y permitir consultas
-- eficientes (ej. "productos en talla M").
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS productos (
    id               VARCHAR(100) PRIMARY KEY,   -- 'camiseta-costa' (string como en el front)
    categoria_id     VARCHAR(40) NOT NULL REFERENCES categorias(id),
    nombre           VARCHAR(200) NOT NULL,
    precio           BIGINT NOT NULL,             -- COP entero (ej. 129900)
    precio_referencia BIGINT,                     -- compareAt (precio tachado), opcional
    descripcion      TEXT NOT NULL,
    material         VARCHAR(200),
    detalles         TEXT[],                      -- array de detalles (align con details[])
    rating           DECIMAL(3,2) NOT NULL DEFAULT 0, -- 4.8, 5.00...
    total_resenas    INTEGER NOT NULL DEFAULT 0,  -- reviews count
    es_nuevo         BOOLEAN NOT NULL DEFAULT FALSE,
    destacado        BOOLEAN NOT NULL DEFAULT FALSE,
    badge            VARCHAR(50),                 -- 'Best seller', 'Edición limitada'...
    activo           BOOLEAN NOT NULL DEFAULT TRUE,
    creado_en        TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    actualizado_en   TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_precio_positivo CHECK (precio >= 0),
    CONSTRAINT chk_precio_ref CHECK (precio_referencia IS NULL OR precio_referencia >= 0),
    CONSTRAINT chk_rating_rango CHECK (rating >= 0 AND rating <= 5)
);

-- ----------------------------------------------------------------------------
-- Tabla: producto_imagenes
-- ¿Por qué? Product.images es un array de URLs. Al normalizarlo se puede
-- recuperar la galería por producto, ordenar imágenes y agregar metadatos
-- (alt, orden) sin repetir el producto.
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS producto_imagenes (
    id            BIGSERIAL PRIMARY KEY,
    producto_id   VARCHAR(100) NOT NULL REFERENCES productos(id) ON DELETE CASCADE,
    url           TEXT NOT NULL,
    orden         INTEGER NOT NULL DEFAULT 0,
    es_principal  BOOLEAN NOT NULL DEFAULT FALSE
);

-- ----------------------------------------------------------------------------
-- Tabla: producto_colores
-- ¿Por qué? Product.colors es [{name, hex}}. Se normaliza para permitir el
-- selector de color en el quick view y filtrar por disponibilidad de color.
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS producto_colores (
    id          BIGSERIAL PRIMARY KEY,
    producto_id VARCHAR(100) NOT NULL REFERENCES productos(id) ON DELETE CASCADE,
    nombre      VARCHAR(80) NOT NULL,   -- 'Blanco', 'Azul marea'...
    codigo_hex  VARCHAR(7) NOT NULL,    -- '#f4f1ea'
    orden       INTEGER NOT NULL DEFAULT 0
);

-- ----------------------------------------------------------------------------
-- Tabla: producto_tallas
-- ¿Por qué? Product.sizes es un array de strings. Al normalizarlo se valida
-- qué tallas existen por producto y se facilita el stock por talla.
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS producto_tallas (
    id          BIGSERIAL PRIMARY KEY,
    producto_id VARCHAR(100) NOT NULL REFERENCES productos(id) ON DELETE CASCADE,
    talla       VARCHAR(20) NOT NULL,   -- 'S', 'M', '38', 'Única'...
    orden       INTEGER NOT NULL DEFAULT 0
);

-- ----------------------------------------------------------------------------
-- Tabla: producto_inventario (variantes)
-- ¿Por qué? El carrito del frontend agrupa por key = `${product.id}__${size}__${color}`.
-- Esta tabla representa cada variante (producto + talla + color) con su propio
-- stock y, si en el futuro se requiere, precio diferenciado por variante.
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS producto_inventario (
    id           BIGSERIAL PRIMARY KEY,
    producto_id  VARCHAR(100) NOT NULL REFERENCES productos(id) ON DELETE CASCADE,
    talla_id     BIGINT NOT NULL REFERENCES producto_tallas(id),
    color_id     BIGINT NOT NULL REFERENCES producto_colores(id),
    stock        INTEGER NOT NULL DEFAULT 0,
    disponible   BOOLEAN NOT NULL DEFAULT TRUE,
    UNIQUE (producto_id, talla_id, color_id)   -- una variante por combinación
);

-- ----------------------------------------------------------------------------
-- Tabla: roles
-- ¿Por qué? AGENTS.md indica que la administración de colecciones y productos
-- debe protegerse con autorización verificada en el backend. Ocultar botones
-- en Angular NO es control de acceso.
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS roles (
    id          BIGSERIAL PRIMARY KEY,
    nombre      VARCHAR(50) NOT NULL UNIQUE, -- 'CLIENTE', 'ADMIN'
    descripcion VARCHAR(200)
);

-- ----------------------------------------------------------------------------
-- Tabla: usuarios
-- ¿Por qué? auth-modal tiene login/register con name, email, password. Debe
-- ser verificada por el backend (nunca confiar solo en el frontend). No se
-- guarda token en localStorage como autoridad real.
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS usuarios (
    id             BIGSERIAL PRIMARY KEY,
    nombre         VARCHAR(150) NOT NULL,
    email          VARCHAR(200) NOT NULL UNIQUE,
    password_hash  VARCHAR(255) NOT NULL, -- nunca guardar texto plano
    verificado     BOOLEAN NOT NULL DEFAULT FALSE,
    activo         BOOLEAN NOT NULL DEFAULT TRUE,
    creado_en      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    actualizado_en TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- ----------------------------------------------------------------------------
-- Tabla: usuario_roles
-- ¿Por qué? Relación muchos-a-muchos entre usuarios y roles para soportar
-- administración autorizada en el futuro.
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS usuario_roles (
    usuario_id BIGINT NOT NULL REFERENCES usuarios(id) ON DELETE CASCADE,
    rol_id     BIGINT NOT NULL REFERENCES roles(id) ON DELETE CASCADE,
    PRIMARY KEY (usuario_id, rol_id)
);

-- ----------------------------------------------------------------------------
-- Tabla: pedidos
-- ¿Por qué? checkout-modal genera ConfirmedOrder con reference, datos del
-- cliente, subtotal, descuento, envío y total. Aquí se persiste el pedido real
-- (cuando haya backend) y se vincula con el usuario autenticado.
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS pedidos (
    id              BIGSERIAL PRIMARY KEY,
    referencia      VARCHAR(50) NOT NULL UNIQUE, -- 'MAR-XXXXXX'
    usuario_id      BIGINT REFERENCES usuarios(id), -- NULL si invitado
    nombre_cliente  VARCHAR(150) NOT NULL,
    email           VARCHAR(200) NOT NULL,
    telefono        VARCHAR(50) NOT NULL,
    direccion       TEXT NOT NULL,
    metodo_pago     VARCHAR(50) NOT NULL, -- 'efectivo', 'transferencia', 'contraentrega'
    subtotal        BIGINT NOT NULL,      -- COP
    descuento       BIGINT NOT NULL DEFAULT 0, -- COP
    envio           BIGINT NOT NULL DEFAULT 0,  -- COP
    total           BIGINT NOT NULL,      -- COP
    estado          VARCHAR(40) NOT NULL DEFAULT 'PENDIENTE',
    creado_en       TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_total_positivo CHECK (total >= 0)
);

-- ----------------------------------------------------------------------------
-- Tabla: pedido_items
-- ¿Por qué? Cada pedido contiene varios ítems con su talla, color, precio
-- unitario y cantidad (align con CartItem del front).
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS pedido_items (
    id              BIGSERIAL PRIMARY KEY,
    pedido_id       BIGINT NOT NULL REFERENCES pedidos(id) ON DELETE CASCADE,
    producto_id     VARCHAR(100) NOT NULL REFERENCES productos(id),
    inventario_id   BIGINT REFERENCES producto_inventario(id),
    nombre_producto VARCHAR(200) NOT NULL, -- desnormalizado para historial
    talla           VARCHAR(20) NOT NULL,
    color           VARCHAR(80) NOT NULL,
    precio_unitario BIGINT NOT NULL,        -- COP en momento de compra
    cantidad        INTEGER NOT NULL CHECK (cantidad >= 1),
    subtotal_item   BIGINT NOT NULL           -- precio_unitario * cantidad
);

-- ----------------------------------------------------------------------------
-- Tabla: pagos
-- ¿Por qué? Auditoría de pagos. NUNCA almacenar números de tarjeta, CVV ni
-- datos sensibles de pago (PCI). Solo referencia, método, estado y monto. La
-- confirmación real debe venir del backend/proveedor de pagos.
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS pagos (
    id               BIGSERIAL PRIMARY KEY,
    pedido_id        BIGINT NOT NULL UNIQUE REFERENCES pedidos(id),
    referencia_externa VARCHAR(150), -- referencia del proveedor (si aplica)
    metodo           VARCHAR(50) NOT NULL,
    monto            BIGINT NOT NULL,    -- COP
    estado           VARCHAR(40) NOT NULL, -- 'PENDIENTE', 'APROBADO', 'RECHAZADO'
    creado_en        TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    actualizado_en   TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- ----------------------------------------------------------------------------
-- Tabla: reseñas
-- ¿Por qué? El frontend tiene Review con name, location, rating, text,
-- product, verified. Se asocian a un producto para mostrar opiniones
-- verificadas en el carrusel de la portada.
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS reseñas (
    id          BIGSERIAL PRIMARY KEY,
    producto_id VARCHAR(100) NOT NULL REFERENCES productos(id),
    usuario_id  BIGINT REFERENCES usuarios(id), -- NULL si invitado/anónimo
    nombre      VARCHAR(150) NOT NULL,
    ubicacion   VARCHAR(100), -- 'Bogotá', 'Medellín'...
    calificacion INTEGER NOT NULL CHECK (calificacion >= 1 AND calificacion <= 5),
    comentario  TEXT NOT NULL,
    verificada  BOOLEAN NOT NULL DEFAULT FALSE,
    creado_en   TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- ----------------------------------------------------------------------------
-- Tabla: configuracion_negocio
-- ¿Por qué? cart.service.ts define constantes de negocio: descuento 10 %,
-- umbral $500.000 para descuento y envío gratis, envío $15.000 por debajo.
-- Guardarlas en BD permite ajustarlas sin redeploy y aplicarlas desde el
-- backend al calcular totales.
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS configuracion_negocio (
    id                     INTEGER PRIMARY KEY DEFAULT 1 CHECK (id = 1), -- singleton
    descuento_porcentaje   DECIMAL(5,2) NOT NULL DEFAULT 10.00,
    umbral_descuento       BIGINT NOT NULL DEFAULT 500000,   -- COP
    costo_envio            BIGINT NOT NULL DEFAULT 15000,     -- COP
    cantidad_maxima_item   INTEGER NOT NULL DEFAULT 99,       -- MAX_QUANTITY del front
    actualizado_en         TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- ----------------------------------------------------------------------------
-- Índices útiles para consultas del catálogo y carrito
-- ----------------------------------------------------------------------------
CREATE INDEX IF NOT EXISTS idx_productos_categoria     ON productos(categoria_id);
CREATE INDEX IF NOT EXISTS idx_productos_destacado     ON productos(destacado) WHERE activo = TRUE;
CREATE INDEX IF NOT EXISTS idx_productos_activo        ON productos(activo);
CREATE INDEX IF NOT EXISTS idx_inventario_producto     ON producto_inventario(producto_id, disponible);
CREATE INDEX IF NOT EXISTS idx_pedidos_usuario         ON pedidos(usuario_id);
CREATE INDEX IF NOT EXISTS idx_pedidos_referencia      ON pedidos(referencia);
CREATE INDEX IF NOT EXISTS idx_resenas_producto        ON reseñas(producto_id, verificada);

-- ============================================================================
-- FIN DEL ESQUEMA
-- ============================================================================
