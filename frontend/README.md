# MAREA Atelier — Ecommerce de moda

Frontend de tienda de ropa construido con Angular 22, signals y Tailwind CSS 4. Incluye modo claro/oscuro, carrito persistente y checkout simulado.

## Requisitos

- Node.js 20+ (probado con Node 24)
- npm 11+

## Desarrollo

```bash
npm install
npx ng serve
```

`ng serve` inicia el servidor de desarrollo de Angular y recompila la aplicación al detectar cambios. Se ejecuta con `npx` para usar la CLI instalada en el proyecto; no hace falta instalar `ng` globalmente.

También puedes iniciar el servidor con el script equivalente:

```bash
npm start
```

La app queda disponible en `http://localhost:4200/`.

## Build de producción

```bash
npm run build
```

Los archivos se generan en `dist/Mi-Tienda/browser/`.

## Pruebas

```bash
npm test -- --watch=false
```

## Funcionalidades

- **Inicio**: hero con carrusel automático (pausa al pasar el cursor o al enfocar controles), franja de beneficios y valores.
- **Catálogo**: 15 productos, búsqueda en vivo, filtros por categoría, talla, precio máximo y novedades, orden por precio/valoración.
- **Tarjetas de producto**: galería de imágenes con transición al hover, badges, colores y compra rápida.
- **Detalle (vista rápida)**: selector de color y talla, cantidad, guía de tallas, añadir al carrito.
- **Carrito**: panel lateral, persistencia en `localStorage` (`marea-cart`), descuento del 10 % y envío gratis desde `$500.000`, cobro de envío de `$15.000` por debajo del umbral y checkout simulado.
- **Cuenta**: modal de inicio de sesión / registro (demo, sin backend).
- **Opiniones**: carrusel de reseñas verificadas con avance automático cada 5 s, flechas, indicadores y tarjetas de altura uniforme.
- **Contacto**: formulario reactivo con validación y confirmación y mapa del atelier.
- **Footer**: navegación, newsletter con validación, redes sociales, mapa de Parque 93 y logos de pago (Visa, Mastercard, PSE, Nequi y Efecty).
- **Experiencia**: botón flotante de WhatsApp, modo claro/oscuro persistente (`marea-theme`), notificaciones toast, volver arriba, navegación móvil y soporte de movimiento reducido.

## Estructura

```
src/app/
├── core/
│   ├── data/          # catálogo, slides y reseñas
│   ├── models/        # tipos de producto y filtros
│   ├── services/      # carrito, tienda, tema, toasts, productos
│   └── utils/         # formato de precios COP y movimiento reducido
├── features/home/
│   ├── home.component.*
│   └── sections/      # hero, catálogo, editorial, opiniones, contacto
└── shared/            # header, footer, tarjeta, modales, carrito, toast
```

## Despliegue en GitHub Pages

El sitio se publica automáticamente con el workflow `.github/workflows/deploy-pages.yml` en cada push a `main`.

- URL: `https://enrike3596.github.io/Ecommerce---Mi-tienda/`
- El build se genera con `--base-href /Ecommerce---Mi-tienda/`, obligatorio para que los assets carguen desde la subruta del repositorio.
- El workflow publica `dist/Mi-Tienda/browser` como artefacto de Pages.
- **Requisito único:** en **Settings → Pages → Build and deployment → Source** debe estar seleccionado **GitHub Actions** (no "Deploy from a branch"). Después, ejecuta el workflow desde **Actions → Deploy to GitHub Pages → Run workflow**.

## Notas

- Precios en COP con `Intl.NumberFormat('es-CO')`; 10 % de descuento y envío gratis desde `$500.000`; envío de `$15.000` en compras menores.
- Las imágenes provienen de Unsplash y los mapas de Google Maps Embed.
- El pago y la autenticación son demostrativos: no se envía información a ningún servidor.
