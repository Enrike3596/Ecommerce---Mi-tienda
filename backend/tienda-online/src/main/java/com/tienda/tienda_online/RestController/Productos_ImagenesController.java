package com.tienda.tienda_online.RestController; // Declara el paquete al que pertenece este controlador REST.

import com.tienda.tienda_online.Dtos.Productos_ImagenesDTO; // Importa el DTO que transporta los datos de imagen de producto.
import com.tienda.tienda_online.Service.Productos_ImagenesService; // Importa el servicio de lógica de negocio de imágenes de producto.
import jakarta.validation.Valid; // Importa @Valid para validar los DTOs de entrada según las restricciones definidas.
import org.springframework.http.ResponseEntity; // Importa ResponseEntity para construir respuestas HTTP con código de estado y cuerpo.
import org.springframework.web.bind.annotation.*; // Importa todas las anotaciones de Spring MVC para endpoints REST.
import java.util.List; // Importa List para trabajar con colecciones de elementos en las respuestas.

@RestController // @RestController indica que esta clase expone endpoints REST y serializa los objetos devueltos a JSON automáticamente.
@RequestMapping("/api/producto-imagenes") // @RequestMapping define la ruta base de este controlador: todas las rutas comenzarán con /api/producto-imagenes.
public class Productos_ImagenesController {

    private final Productos_ImagenesService productosImagenesService; // Atributo final que almacena la referencia al servicio de imágenes de producto.

    // Constructor que recibe el servicio; Spring lo inyecta automáticamente al crear el controlador.
    public Productos_ImagenesController(Productos_ImagenesService productosImagenesService) {
        this.productosImagenesService = productosImagenesService; // Asigna el servicio inyectado al atributo de la clase para usarlo en los endpoints.
    }

    // @GetMapping expone GET /api/producto-imagenes para listar todas las imágenes de producto registradas.
    @GetMapping
    public ResponseEntity<List<Productos_ImagenesDTO>> listarTodos() { // Endpoint que devuelve la lista completa de imágenes de producto.
        List<Productos_ImagenesDTO> imagenes = productosImagenesService.listarTodos(); // Llama al servicio para obtener todas las imágenes convertidas a DTO.
        return ResponseEntity.ok(imagenes); // Devuelve HTTP 200 OK con la lista de imágenes en el cuerpo de la respuesta.
    }

    // @GetMapping("/{id}") expone GET /api/producto-imagenes/{id} para buscar una imagen de producto por su ID.
    @GetMapping("/{id}")
    public ResponseEntity<Productos_ImagenesDTO> buscarPorId(@PathVariable Long id) { // Endpoint que busca una imagen de producto por su ID recibido en la URL.
        // @PathVariable Long id vincula el valor de {id} en la URL al parámetro id del método.
        Productos_ImagenesDTO imagen = productosImagenesService.buscarPorId(id); // Llama al servicio para buscar la imagen por ID.
        return ResponseEntity.ok(imagen); // Devuelve HTTP 200 OK con la imagen encontrada en el cuerpo.
    }

    // @GetMapping("/producto/{productoId}") expone GET /api/producto-imagenes/producto/{productoId} para listar las imágenes de un producto.
    @GetMapping("/producto/{productoId}")
    public ResponseEntity<List<Productos_ImagenesDTO>> listarPorProducto(@PathVariable String productoId) { // Endpoint que lista las imágenes de un producto respetando el orden de visualización.
        // @PathVariable String productoId vincula el valor de {productoId} en la URL al parámetro productoId del método.
        List<Productos_ImagenesDTO> imagenes = productosImagenesService.listarPorProducto(productoId); // Llama al servicio para obtener las imágenes del producto ordenadas por orden de visualización.
        return ResponseEntity.ok(imagenes); // Devuelve HTTP 200 OK con la lista de imágenes del producto en el cuerpo.
    }

    // @GetMapping("/principal/{productoId}") expone GET /api/producto-imagenes/principal/{productoId} para obtener la imagen principal de un producto.
    @GetMapping("/principal/{productoId}")
    public ResponseEntity<Productos_ImagenesDTO> obtenerImagenPrincipal(@PathVariable String productoId) { // Endpoint que obtiene la imagen principal de un producto para mostrarla como portada.
        // @PathVariable String productoId vincula el valor de {productoId} en la URL al parámetro productoId del método.
        Productos_ImagenesDTO imagenPrincipal = productosImagenesService.obtenerImagenPrincipal(productoId); // Llama al servicio para obtener la imagen principal del producto.
        return ResponseEntity.ok(imagenPrincipal); // Devuelve HTTP 200 OK con la imagen principal en el cuerpo.
    }

    // @PostMapping expone POST /api/producto-imagenes para crear una nueva imagen de producto.
    @PostMapping
    public ResponseEntity<Productos_ImagenesDTO> crear(@Valid @RequestBody Productos_ImagenesDTO dto) { // Endpoint que crea una imagen de producto a partir del JSON recibido en el cuerpo de la solicitud.
        // @Valid valida el DTO de entrada (@NotBlank, @PositiveOrZero, etc.) antes de ejecutar el método.
        // @RequestBody Productos_ImagenesDTO dto deserializa el JSON del cuerpo de la petición en un objeto Productos_ImagenesDTO.
        Productos_ImagenesDTO imagenCreada = productosImagenesService.crear(dto); // Llama al servicio para crear la imagen de producto aplicando las validaciones de negocio.
        return ResponseEntity.status(org.springframework.http.HttpStatus.CREATED).body(imagenCreada); // Devuelve HTTP 201 Created con la imagen creada en el cuerpo.
    }

    // @PutMapping("/{id}") expone PUT /api/producto-imagenes/{id} para actualizar una imagen de producto existente.
    @PutMapping("/{id}")
    public ResponseEntity<Productos_ImagenesDTO> actualizar(@PathVariable Long id, @Valid @RequestBody Productos_ImagenesDTO dto) { // Endpoint que actualiza una imagen de producto por su ID con los datos recibidos en el cuerpo.
        // @PathVariable Long id vincula el valor de {id} en la URL al parámetro id del método.
        // @Valid valida el DTO de entrada antes de procesar la actualización.
        // @RequestBody Productos_ImagenesDTO dto deserializa el JSON del cuerpo de la petición en un objeto Productos_ImagenesDTO con los nuevos datos.
        Productos_ImagenesDTO imagenActualizada = productosImagenesService.actualizar(id, dto); // Llama al servicio para actualizar la imagen de producto aplicando las validaciones de negocio.
        return ResponseEntity.ok(imagenActualizada); // Devuelve HTTP 200 OK con la imagen de producto actualizada en el cuerpo.
    }

    // @DeleteMapping("/{id}") expone DELETE /api/producto-imagenes/{id} para eliminar una imagen de producto por su ID.
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) { // Endpoint que elimina una imagen de producto de la base de datos por su ID.
        // @PathVariable Long id vincula el valor de {id} en la URL al parámetro id del método.
        productosImagenesService.eliminar(id); // Llama al servicio para eliminar la imagen de producto físicamente de la base de datos.
        return ResponseEntity.noContent().build(); // Devuelve HTTP 204 No Content indicando que la operación se realizó correctamente pero no hay cuerpo de respuesta.
    }
}
