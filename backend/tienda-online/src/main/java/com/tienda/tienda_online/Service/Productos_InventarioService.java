package com.tienda.tienda_online.Service; // Declara el paquete al que pertenece esta clase.

import com.tienda.tienda_online.Dtos.Productos_InventarioDTO; // Importa el DTO que transporta los datos de inventario de producto.
import com.tienda.tienda_online.Entity.Productos; // Importa la entidad JPA de productos (relación muchos a uno).
import com.tienda.tienda_online.Entity.Productos_Inventario; // Importa la entidad JPA de inventario de producto (variantes).
import com.tienda.tienda_online.Entity.Producto_Colores; // Importa la entidad JPA de colores de producto.
import com.tienda.tienda_online.Entity.Productos_Tallas; // Importa la entidad JPA de tallas de producto.
import com.tienda.tienda_online.Repository.Producto_ColoresRepository; // Repositorio para resolver la relación color.
import com.tienda.tienda_online.Repository.Productos_InventarioRepository; // Importa el repositorio de Spring Data JPA para inventario de producto.
import com.tienda.tienda_online.Repository.ProductosRepository; // Repositorio para resolver la relación producto.
import com.tienda.tienda_online.Repository.Productos_TallasRepository; // Repositorio para resolver la relación talla.
import org.springframework.stereotype.Service; // Importa @Service para marcar esta clase como componente de lógica de negocio.
import org.springframework.transaction.annotation.Transactional; // Importa @Transactional para gestionar transacciones de base de datos.
import java.util.List; // Importa List para trabajar con colecciones.
import java.util.stream.Collectors; // Importa Collectors para transformar colecciones.

@Service // @Service indica a Spring que esta clase es un bean de servicio gestionado por el contenedor.
public class Productos_InventarioService {

    private final Productos_InventarioRepository productosInventarioRepository; // Repositorio para acceder a los datos de inventario de producto.
    private final ProductosRepository productosRepository; // Repositorio para obtener la entidad Productos al asignar la relación.
    private final Productos_TallasRepository productosTallasRepository; // Repositorio para obtener la entidad Productos_Tallas al asignar la relación.
    private final Producto_ColoresRepository productoColoresRepository; // Repositorio para obtener la entidad Producto_Colores al asignar la relación.

    // Constructor que recibe los 4 repositorios; Spring los inyecta automáticamente al crear el servicio.
    public Productos_InventarioService(
            Productos_InventarioRepository productosInventarioRepository,
            ProductosRepository productosRepository,
            Productos_TallasRepository productosTallasRepository,
            Producto_ColoresRepository productoColoresRepository) {
        this.productosInventarioRepository = productosInventarioRepository; // Asigna el repositorio de inventario al atributo de la clase.
        this.productosRepository = productosRepository; // Asigna el repositorio de productos al atributo de la clase.
        this.productosTallasRepository = productosTallasRepository; // Asigna el repositorio de tallas al atributo de la clase.
        this.productoColoresRepository = productoColoresRepository; // Asigna el repositorio de colores al atributo de la clase.
    }

    // @Transactional(readOnly = true) porque solo lee inventario sin modificarlo.
    @Transactional(readOnly = true)
    public List<Productos_InventarioDTO> listarTodos() { // Devuelve una lista de DTOs con todos los registros de inventario de producto.
        return productosInventarioRepository.findAll() // Obtiene todas las entidades de inventario de producto de la base de datos.
                .stream() // Convierte la lista en un flujo para transformar cada elemento.
                .map(inventario -> convertirEntidadADTO(inventario)) // Transforma cada entidad en su DTO equivalente.
                .collect(Collectors.toList()); // Reúne los DTOs en una lista y la devuelve.
    }

    // @Transactional(readOnly = true) porque solo consulta un registro de inventario existente.
    @Transactional(readOnly = true)
    public Productos_InventarioDTO buscarPorId(Long id) { // Busca un registro de inventario por su ID y devuelve su DTO.
        Productos_Inventario inventario = productosInventarioRepository.findById(id) // Intenta obtener el inventario por su ID (devuelve Optional).
                .orElseThrow(() -> new RuntimeException("Inventario de producto no encontrado con id: " + id)); // Si no existe, lanza una excepción.
        return convertirEntidadADTO(inventario); // Convierte la entidad en DTO y la devuelve.
    }

    // @Transactional(readOnly = true) porque solo busca una variante específica sin modificarla.
    @Transactional(readOnly = true)
    public Productos_InventarioDTO buscarVariante(String productoId, Long tallaId, Long colorId) { // Busca la variante exacta de un producto según talla y color para consultar su stock.
        Productos_Inventario inventario = productosInventarioRepository.findByProducto_IdAndTalla_IdAndColor_Id(productoId, tallaId, colorId) // Consulta la variante exacta por producto, talla y color.
                .orElseThrow(() -> new RuntimeException("Variante de inventario no encontrada para producto: " + productoId + ", talla: " + tallaId + ", color: " + colorId)); // Si no existe, lanza una excepción.
        return convertirEntidadADTO(inventario); // Convierte la entidad en DTO y la devuelve.
    }

    // @Transactional(readOnly = true) porque solo lista variantes disponibles sin modificarlas.
    @Transactional(readOnly = true)
    public List<Productos_InventarioDTO> listarDisponiblesPorProducto(String productoId) { // Lista las variantes disponibles de un producto para validar compras.
        return productosInventarioRepository.findByProducto_IdAndDisponibleTrue(productoId) // Obtiene las variantes disponibles (con stock) del producto.
                .stream() // Convierte en flujo para transformar cada entidad.
                .map(inventario -> convertirEntidadADTO(inventario)) // Transforma cada entidad en su DTO.
                .collect(Collectors.toList()); // Reúne los DTOs en una lista y la devuelve.
    }

    // @Transactional porque crea un nuevo registro de inventario en la base de datos.
    @Transactional
    public Productos_InventarioDTO crear(Productos_InventarioDTO dto) { // Crea un nuevo registro de inventario a partir de los datos del DTO.
        Productos_Inventario inventario = new Productos_Inventario(); // Instancia una nueva entidad de inventario vacía.

        // Resuelve las relaciones ManyToOne: busca las entidades relacionadas por sus IDs y las asigna.
        Productos producto = productosRepository.findById(dto.getProductoId()) // Obtiene el producto asociado por su ID.
                .orElseThrow(() -> new RuntimeException("Producto no encontrado con id: " + dto.getProductoId()));
        inventario.setProducto(producto); // Asigna la entidad Productos a la relación del inventario.

        Productos_Tallas talla = productosTallasRepository.findById(dto.getTallaId()) // Obtiene la talla asociada por su ID.
                .orElseThrow(() -> new RuntimeException("Talla no encontrada con id: " + dto.getTallaId()));
        inventario.setTalla(talla); // Asigna la entidad Productos_Tallas a la relación del inventario.

        Producto_Colores color = productoColoresRepository.findById(dto.getColorId()) // Obtiene el color asociado por su ID.
                .orElseThrow(() -> new RuntimeException("Color no encontrado con id: " + dto.getColorId()));
        inventario.setColor(color); // Asigna la entidad Producto_Colores a la relación del inventario.

        inventario.setStock(dto.getStock() != null ? dto.getStock() : 0); // Asigna la cantidad en stock; si es null, usa 0.
        inventario.setDisponible(dto.getDisponible() != null ? dto.getDisponible() : true); // Asigna si está disponible para venta; si es null, usa true.

        Productos_Inventario inventarioGuardado = productosInventarioRepository.save(inventario); // Guarda la entidad en la base de datos y devuelve la entidad persistida.
        return convertirEntidadADTO(inventarioGuardado); // Convierte la entidad guardada en DTO y la devuelve.
    }

    // @Transactional porque modifica un registro de inventario existente en la base de datos.
    @Transactional
    public Productos_InventarioDTO actualizar(Long id, Productos_InventarioDTO dto) { // Actualiza los datos de un registro de inventario existente por su ID.
        Productos_Inventario inventario = productosInventarioRepository.findById(id) // Busca el inventario existente por su ID.
                .orElseThrow(() -> new RuntimeException("Inventario de producto no encontrado con id: " + id)); // Si no existe, lanza una excepción.

        inventario.setStock(dto.getStock()); // Actualiza la cantidad en stock con el valor recibido en el DTO.
        inventario.setDisponible(dto.getDisponible()); // Actualiza si la variante está disponible para venta.

        Productos_Inventario inventarioActualizado = productosInventarioRepository.save(inventario); // Persiste los cambios y devuelve la entidad actualizada.
        return convertirEntidadADTO(inventarioActualizado); // Convierte la entidad actualizada en DTO y la devuelve.
    }

    // @Transactional porque elimina un registro de la base de datos.
    @Transactional
    public void eliminar(Long id) { // Elimina un registro de inventario de la base de datos por su ID.
        if (!productosInventarioRepository.existsById(id)) { // Verifica si el registro existe antes de intentar borrarlo.
            throw new RuntimeException("Inventario de producto no encontrado con id: " + id); // Si no existe, lanza una excepción informativa.
        }
        productosInventarioRepository.deleteById(id); // Borra el registro de inventario con ese ID de la base de datos.
    }

    // Método privado auxiliar que convierte una entidad Productos_Inventario en su DTO Productos_InventarioDTO.
    private Productos_InventarioDTO convertirEntidadADTO(Productos_Inventario inventario) {
        Productos_InventarioDTO dto = new Productos_InventarioDTO(); // Crea una instancia vacía del DTO.
        dto.setId(inventario.getId()); // Copia el ID de la entidad al DTO.
        dto.setProductoId(inventario.getProducto().getId()); // Copia el ID del producto relacionado al DTO.
        dto.setTallaId(inventario.getTalla().getId()); // Copia el ID de la talla relacionada al DTO.
        dto.setColorId(inventario.getColor().getId()); // Copia el ID del color relacionado al DTO.
        dto.setStock(inventario.getStock()); // Copia la cantidad en stock al DTO.
        dto.setDisponible(inventario.getDisponible()); // Copia si está disponible al DTO.
        return dto; // Devuelve el DTO poblado.
    }
}
