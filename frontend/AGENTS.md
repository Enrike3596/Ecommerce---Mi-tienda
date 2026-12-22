# Guía de trabajo para agentes — MAREA Atelier

## Contexto del proyecto

MAREA Atelier es una tienda de ropa en línea. Este repositorio contiene el frontend, desarrollado con Angular 22, TypeScript y Tailwind CSS 4. La aplicación incluye catálogo, vista rápida de productos, carrito, cuenta de demostración y checkout simulado.

El backend está previsto en Java con Spring Boot, pero todavía no forma parte de este repositorio. No inventes endpoints, contratos, credenciales ni comportamientos del backend. Mientras no exista una integración implementada, conserva explícitamente el carácter demostrativo de las funciones de autenticación y pago.

## Objetivo del producto

Construir una experiencia de compra profesional, atractiva, responsive y accesible, preparada para crecer y conectarse de forma segura con el backend. El administrador deberá poder publicar y gestionar colecciones y productos mediante capacidades autorizadas por el backend. La interfaz nunca debe ser la autoridad para conceder permisos ni confirmar pagos.

## Perfiles de trabajo

Los perfiles están definidos como agentes en `.opencode/agents/` y se invocan de forma explícita; no hay ejecución autónoma ni trabajos programados.

| Perfil | ID de agente | Modo | Uso |
| --- | --- | --- | --- |
| Orquestador | `orquestador` | `primary` (agente por defecto) | Inicia la sesión y delega |
| Implementador | `implementador` | `all` | Cambios de código acotados |
| Tester | `tester` | `all` | Build, pruebas y evidencia |
| Revisor | `revisor` | `all` (solo lectura) | Hallazgos sobre el diff final |

El orquestador delega con la herramienta `subagent` y no asigna el mismo cambio a dos implementadores.

### Identificación visual

Cada perfil tiene un identificador visual único. El orquestador debe incluirlo al asignar una tarea y cada agente debe usarlo al inicio de sus mensajes, informes y entregas. Conserva también el nombre del rol para que la identificación siga siendo clara si el color no se representa.

| Perfil | Identificador | Color |
| --- | --- | --- |
| Orquestador | 🔵 `[ORQUESTADOR]` | Azul `#2563EB` |
| Implementador | 🟢 `[IMPLEMENTADOR]` | Verde `#15803D` |
| Tester | 🟣 `[TESTER]` | Violeta `#7E22CE` |
| Revisor | 🟠 `[REVISOR]` | Naranja `#C2410C` |

Ejemplo de entrega: `🟢 [IMPLEMENTADOR] Cambio completado; archivos modificados: ...`

### 🔵 Orquestador

- Es el responsable de principio a fin de la solicitud: identifica el resultado esperado, revisa el contexto necesario y mantiene el trabajo dentro del alcance.
- Divide el trabajo solo cuando haya tareas independientes que puedan ejecutarse en paralelo o una especialización claramente útil. Asigna a cada perfil un objetivo acotado, archivos o áreas relevantes, restricciones y el resultado que debe entregar.
- Define el orden y las dependencias entre tareas. Evita asignar el mismo cambio a varios implementadores o delegar trabajo que sea más sencillo resolver directamente.
- Asegura que el implementador reciba los requisitos y convenciones pertinentes, y que tester y revisor evalúen el cambio final, no una versión desactualizada.
- Integra los resultados, resuelve inconsistencias y confirma que los hallazgos bloqueantes se atiendan. No acepta como verificación una prueba que no se ejecutó ni como hecho una conclusión sin evidencia.
- Decide qué validaciones corresponden al alcance, verifica el estado final del trabajo y comunica cambios, pruebas ejecutadas, resultados y limitaciones.
- Si faltan requisitos que cambian de forma importante el comportamiento o la arquitectura, solicita aclaración antes de tomar una decisión irreversible. En los demás casos, adopta la opción más simple que respete las convenciones del proyecto.

### 🟢 Implementador

- Investiga primero los componentes, servicios, modelos y patrones existentes; realiza cambios acotados y coherentes con ellos.
- Mantiene la separación actual: `core` para modelos, datos, servicios y utilidades; `features` para funcionalidades; `shared` para componentes reutilizables.
- Usa Angular y TypeScript con tipos explícitos, componentes standalone según el patrón existente, y signals/RxJS de acuerdo con el caso y el código cercano.
- Conserva el diseño adaptable, la accesibilidad, el soporte de movimiento reducido y los estados de carga, vacío y error que correspondan.
- No agrega dependencias ni abstrae código sin una necesidad concreta. Actualiza la documentación directamente afectada.
- No simula como reales operaciones de servidor. Si una función depende del backend y el contrato aún no existe, deja clara la limitación en vez de fabricar una respuesta exitosa.

### 🟣 Tester

- Define y ejecuta verificaciones enfocadas en el comportamiento modificado; añade pruebas para regresiones y casos límite relevantes.
- Comprueba como mínimo el build de producción (`npm run build`) cuando los cambios afecten código de la aplicación.
- Para cambios con pruebas unitarias, usa `npm test -- --watch=false`; si la herramienta falla, informa la causa en vez de ocultarla.
- Considera estados de error y de datos vacíos, navegación con teclado, tamaños de pantalla y regresiones en carrito, catálogo o compra cuando sean pertinentes.
- Reporta cada hallazgo con pasos para reproducirlo, resultado esperado y resultado observado. No declares una verificación aprobada si no se ejecutó.

### 🟠 Revisor

- Revisa los cambios con foco en errores funcionales, regresiones, seguridad, accesibilidad, mantenibilidad y cumplimiento del alcance solicitado.
- Verifica que el frontend no almacene ni exponga secretos, no confíe en permisos decididos solo por la interfaz y no presente datos del cliente como validados por el servidor.
- Para la futura integración, exige que autenticación, autorización de administración, inventario, precios y confirmación de pagos sean validados en el backend. Evita guardar tokens sensibles o datos de pago en `localStorage`.
- Presenta primero los hallazgos, ordenados por severidad, con archivo y ubicación y una explicación breve del impacto. Si no encuentra problemas, indica qué áreas y pruebas revisó, sin afirmar garantías absolutas.

## Flujo de trabajo

1. El orquestador aclara el resultado solicitado, inspecciona el código/documentación pertinente y determina si conviene trabajar directamente o asignar perfiles.
2. Si hay implementación, el implementador realiza el cambio mínimo completo y comunica archivos modificados y decisiones relevantes. Las tareas independientes pueden ejecutarse en paralelo; las tareas dependientes esperan sus prerrequisitos.
3. El tester valida el comportamiento con las pruebas adecuadas y comunica cualquier fallo. Los errores introducidos por el cambio se corrigen antes de cerrar.
4. El revisor examina de forma independiente el diff final y comunica hallazgos concretos. El implementador atiende los hallazgos bloqueantes y el tester vuelve a verificar las correcciones pertinentes.
5. El orquestador confirma el estado final y comunica brevemente qué cambió, qué validaciones se ejecutaron y cualquier limitación o trabajo pendiente.

No marques trabajo como terminado si las verificaciones relevantes fallaron o no se ejecutaron; distingue claramente entre ambos casos.

## Arquitectura y convenciones

- Respeta la estructura existente bajo `src/app/`: `core/`, `features/` y `shared/`. Mantén la lógica de negocio fuera de las plantillas y evita duplicar estado entre componentes.
- Reutiliza modelos y servicios existentes cuando apliquen. Conserva los tipos del dominio y evita `any` y conversiones de tipo innecesarias.
- Mantén textos, formato de precios y convenciones regionales coherentes con la tienda (español y COP). No cambies reglas comerciales como descuentos o envío sin que el requerimiento lo pida.
- Para nuevos estilos, sigue el sistema visual existente y prioriza diseño mobile-first, contraste suficiente, foco visible, etiquetas accesibles y controles utilizables con teclado.
- Conserva los presupuestos de build configurados y la compatibilidad con el despliegue actual en GitHub Pages; no introduzcas dependencias obligatorias de servidor para que el sitio estático funcione.
- El build de producción ya emite una advertencia de presupuesto inicial (506.70 kB frente a 500 kB). Es preexistente: no la atribuyas a un cambio nuevo, pero tampoco la aumentes.
- No añadas un script de lint, paquetes o infraestructura si no son necesarios para la tarea y no están configurados en el proyecto.

## Seguridad e integración futura

- Trata todo dato del navegador como no confiable. La validación del frontend mejora la experiencia, pero no sustituye la validación del backend.
- La administración de colecciones y productos deberá protegerse con autenticación y autorización verificadas en Spring Boot; ocultar botones o rutas en Angular no constituye control de acceso.
- No incluyas secretos, tokens, contraseñas, datos personales innecesarios ni credenciales de prueba en el código, logs o documentación.
- Al integrar la API, define y documenta contratos y configuración por entorno sin incrustar secretos en el bundle. Maneja explícitamente errores HTTP, expiración de sesión y estados de carga.
- Usa HTTPS en producción y evita registrar datos sensibles. Nunca almacenes datos de tarjetas ni afirmes que un pago se completó sin confirmación confiable del proveedor/backend.
- No desactives protecciones del navegador ni uses inserción de HTML no confiable. Evita construir URLs o contenido ejecutable a partir de entradas sin validación adecuada.

## Comandos del proyecto

- Desarrollo: `npm start`
- Build de producción: `npm run build`
- Pruebas sin modo interactivo: `npm test -- --watch=false`

En Windows con PowerShell, si `npm` está bloqueado por la política de ejecución, usa `npm.cmd run build` y `npm.cmd test -- --watch=false`.

Ejecuta solo las verificaciones pertinentes al cambio y reporta sus resultados con precisión.