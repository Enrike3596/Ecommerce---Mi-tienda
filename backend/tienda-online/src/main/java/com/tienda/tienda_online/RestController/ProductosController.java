package com.tienda.tienda_online.RestController; // Declara el paquete al que pertenece este controlador REST.

import com.tienda.tienda_online.Dtos.ProductosDTO; // Importa el DTO que transporta los datos del producto entre cliente y backend.
import com.tienda.tienda_online.Service.ProductosService; // Importa el servicio de lógica de negocio de productos.
import jakarta.validation.Valid; // Importa @Valid para validar los DTOs de entrada según las restricciones definidas.
import org.springframework.http.ResponseEntity; // Importa ResponseEntity para construir respuestas HTTP con código de estado y cuerpo.
import org.springframework.web.bind.annotation.*; // Importa todas las anotaciones de Spring MVC para endpoints REST.
import java.util.List; // Importa List para trabajar con colecciones de elementos en las respuestas.

@RestController // @RestController indica que esta clase expone endpoints REST y serializa los objetos devueltos a JSON automáticamente.
@RequestMapping("/api/productos") // @RequestMapping define la ruta base de este controlador: todas las rutas comenzarán con /api/productos.
public class ProductosController {

    private final ProductosService productosService; // Atributo final que almacena la referencia al servicio de productos.

    // Constructor que recibe el servicio; Spring lo inyecta automáticamente al crear el controlador.
    public ProductosController(ProductosService productosService) {
        this.productosService = productosService; // Asigna el servicio inyectado al atributo de la clase para usarlo en los endpoints.
    }

    // @GetMapping expone GET /api/productos para listar todos los productos registrados.
    @GetMapping
    public ResponseEntity<List<ProductosDTO>> listarTodos() { // Endpoint que devuelve la lista completa de productos.
        List<ProductosDTO> productos = productosService.listarTodos(); // Llama al servicio para obtener todos los productos convertidos a DTO.
        return ResponseEntity.ok(productos); // Devuelve HTTP 200 OK con la lista de productos en el cuerpo de la respuesta.
    }

    // @GetMapping("/activos") expone GET /api/productos/activos para listar solo los productos activos ordenados alfabéticamente.
    @GetMapping("/activos")
    public ResponseEntity<List<ProductosDTO>> listarActivos() { // Endpoint que devuelve solo los productos activos para la tienda.
        List<ProductosDTO> productosActivos = productosService.listarActivos(); // Llama al servicio para obtener los productos activos ordenados por nombre.
        return ResponseEntity.ok(productosActivos); // Devuelve HTTP 200 OK con la lista de productos activos en el cuerpo.
    }

    // @GetMapping("/destacados") expone GET /api/productos/destacados para listar productos activos marcados como destacados para la portada.
    @GetMapping("/destacados")
    public ResponseEntity<List<ProductosDTO>> listarDestacados() { // Endpoint que devuelve productos activos marcados como destacados.
        List<ProductosDTO> productosDestacados = productosService.listarDestacados(); // Llama al servicio para obtener los productos destacados.
        return ResponseEntity.ok(productosDestacados); // Devuelve HTTP 200 OK con la lista de productos destacados en el cuerpo.
    }

    // @GetMapping("/nuevos") expone GET /api/productos/nuevos para listar productos activos marcados como novedades.
    @GetMapping("/nuevos")
    public ResponseEntity<List<ProductosDTO>> listarNuevos() { // Endpoint que devuelve productos activos marcados como novedades.
        List<ProductosDTO> productosNuevos = productosService.listarNuevos(); // Llama al servicio para obtener los productos marcados como nuevos.
        return ResponseEntity.ok(productosNuevos); // Devuelve HTTP 200 OK con la lista de productos nuevos en el cuerpo.
    }

    // @GetMapping("/categoria/{categoriaId}") expone GET /api/productos/categoria/{categoriaId} para listar productos de una categoría específica.
    @GetMapping("/categoria/{categoriaId}")
    public ResponseEntity<List<ProductosDTO>> listarPorCategoria(@PathVariable String categoriaId) { // Endpoint que lista los productos activos que pertenecen a una categoría específica.
        // @PathVariable String categoriaId vincula el valor de {categoriaId} en la URL al parámetro categoriaId del método.
        List<ProductosDTO> productos = productosService.listarPorCategoria(categoriaId); // Llama al servicio para obtener los productos de esa categoría.
        return ResponseEntity.ok(productos); // Devuelve HTTP 200 OK con la lista de productos de la categoría en el cuerpo.
    }

    // @GetMapping("/{id}") expone GET /api/productos/{id} para buscar un producto por su ID.
    @GetMapping("/{id}")
    public ResponseEntity<ProductosDTO> buscarPorId(@PathVariable String id) { // Endpoint que busca un producto por su ID recibido en la URL.
        // @PathVariable String id vincula el valor de {id} en la URL al parámetro id del método (String porque el ID de producto es String).
        ProductosDTO producto = productosService.buscarPorId(id); // Llama al servicio para buscar el producto por ID.
        return ResponseEntity.ok(producto); // Devuelve HTTP 200 OK con el producto encontrado en el cuerpo.
    }

    // @PostMapping expone POST /api/productos para crear un nuevo producto.
    @PostMapping
    public ResponseEntity<ProductosDTO> crear(@Valid @RequestBody ProductosDTO dto) { // Endpoint que crea un producto a partir del JSON recibido en el cuerpo de la solicitud.
        // @Valid valida el DTO de entrada (@NotBlank, @NotNull, @PositiveOrZero, etc.) antes de ejecutar el método.
        // @RequestBody ProductosDTO dto deserializa el JSON del cuerpo de la petición en un objeto ProductosDTO.
        ProductosDTO productoCreado = productosService.crear(dto); // Llama al servicio para crear el producto aplicando las validaciones de negocio.
        return ResponseEntity.status(org.springframework.http.HttpStatus.CREATED).body(productoCreado); // Devuelve HTTP 201 Created con el producto creado en el cuerpo.
    }

    // @PutMapping("/{id}") expone PUT /api/productos/{id} para actualizar un producto existente.
    @PutMapping("/{id}")
    public ResponseEntity<ProductosDTO> actualizar(@PathVariable String id, @Valid @RequestBody ProductosDTO dto) { // Endpoint que actualiza un producto por su ID con los datos recibidos en el cuerpo.
        // @PathVariable String id vincula el valor de {id} en la URL al parámetro id del método (String porque el ID de producto es String).
        // @Valid valida el DTO de entrada antes de procesar la actualización.
        // @RequestBody ProductosDTO dto deserializa el JSON del cuerpo de la petición en un objeto ProductosDTO con los nuevos datos.
        ProductosDTO productoActualizado = productosService.actualizar(id, dto); // Llama al servicio para actualizar el producto aplicando las validaciones de negocio.
        return ResponseEntity.ok(productoActualizado); // Devuelve HTTP 200 OK con el producto actualizado en el cuerpo.
    }

    // @DeleteMapping("/{id}") expone DELETE /api/productos/{id} para eliminar un producto por su ID.
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable String id) { // Endpoint que elimina un producto de la base de datos por su ID.
        // @PathVariable String id vincula el valor de {id} en la URL al parámetro id del método (String porque el ID de producto es String).
        productosService.eliminar(id); // Llama al servicio para eliminar el producto físicamente de la base de datos.
        return ResponseEntity.noContent().build(); // Devuelve HTTP 204 No Content indicando que la operación se realizó correctamente pero no hay cuerpo de respuesta.
    }
}
