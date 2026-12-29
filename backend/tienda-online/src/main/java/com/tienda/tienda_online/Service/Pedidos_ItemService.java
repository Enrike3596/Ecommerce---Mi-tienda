package com.tienda.tienda_online.Service; // Declara el paquete al que pertenece esta clase.

import com.tienda.tienda_online.Dtos.Pedidos_ItemDTO; // Importa el DTO que transporta los datos de ítem de pedido.
import com.tienda.tienda_online.Entity.Pedidos; // Importa la entidad JPA de pedidos (relación muchos a uno).
import com.tienda.tienda_online.Entity.Pedidos_Item; // Importa la entidad JPA de ítems de pedido.
import com.tienda.tienda_online.Entity.Productos; // Importa la entidad JPA de productos (relación muchos a uno).
import com.tienda.tienda_online.Entity.Productos_Inventario; // Importa la entidad JPA de inventario de producto (relación muchos a uno).
import com.tienda.tienda_online.Repository.Pedidos_ItemRepository; // Importa el repositorio de Spring Data JPA para ítems de pedido.
import com.tienda.tienda_online.Repository.PedidosRepository; // Repositorio para resolver la relación pedido.
import com.tienda.tienda_online.Repository.ProductosRepository; // Repositorio para resolver la relación producto.
import com.tienda.tienda_online.Repository.Productos_InventarioRepository; // Repositorio para resolver la relación inventario.
import org.springframework.stereotype.Service; // Importa @Service para marcar esta clase como componente de lógica de negocio.
import org.springframework.transaction.annotation.Transactional; // Importa @Transactional para gestionar transacciones de base de datos.
import java.util.List; // Importa List para trabajar con colecciones.
import java.util.stream.Collectors; // Importa Collectors para transformar colecciones.

@Service // @Service indica a Spring que esta clase es un bean de servicio gestionado por el contenedor.
public class Pedidos_ItemService {

    private final Pedidos_ItemRepository pedidosItemRepository; // Repositorio para acceder a los datos de ítems de pedido.
    private final PedidosRepository pedidosRepository; // Repositorio para obtener la entidad Pedidos al asignar la relación.
    private final ProductosRepository productosRepository; // Repositorio para obtener la entidad Productos al asignar la relación.
    private final Productos_InventarioRepository productosInventarioRepository; // Repositorio para obtener la entidad Productos_Inventario al asignar la relación.

    // Constructor que recibe los 4 repositorios; Spring los inyecta automáticamente al crear el servicio.
    public Pedidos_ItemService(
            Pedidos_ItemRepository pedidosItemRepository,
            PedidosRepository pedidosRepository,
            ProductosRepository productosRepository,
            Productos_InventarioRepository productosInventarioRepository) {
        this.pedidosItemRepository = pedidosItemRepository; // Asigna el repositorio de ítems al atributo de la clase.
        this.pedidosRepository = pedidosRepository; // Asigna el repositorio de pedidos al atributo de la clase.
        this.productosRepository = productosRepository; // Asigna el repositorio de productos al atributo de la clase.
        this.productosInventarioRepository = productosInventarioRepository; // Asigna el repositorio de inventario al atributo de la clase.
    }

    // @Transactional(readOnly = true) porque solo lee ítems de pedido sin modificarlos.
    @Transactional(readOnly = true)
    public List<Pedidos_ItemDTO> listarTodos() { // Devuelve una lista de DTOs con todos los ítems de pedido registrados.
        return pedidosItemRepository.findAll() // Obtiene todas las entidades de ítem de pedido de la base de datos.
                .stream() // Convierte la lista en un flujo para transformar cada elemento.
                .map(item -> convertirEntidadADTO(item)) // Transforma cada entidad en su DTO equivalente.
                .collect(Collectors.toList()); // Reúne los DTOs en una lista y la devuelve.
    }

    // @Transactional(readOnly = true) porque solo consulta un ítem de pedido existente.
    @Transactional(readOnly = true)
    public Pedidos_ItemDTO buscarPorId(Long id) { // Busca un ítem de pedido por su ID y devuelve su DTO.
        Pedidos_Item item = pedidosItemRepository.findById(id) // Intenta obtener el ítem por su ID (devuelve Optional).
                .orElseThrow(() -> new RuntimeException("Ítem de pedido no encontrado con id: " + id)); // Si no existe, lanza una excepción.
        return convertirEntidadADTO(item); // Convierte la entidad en DTO y la devuelve.
    }

    // @Transactional(readOnly = true) porque solo lista ítems de un pedido sin modificarlos.
    @Transactional(readOnly = true)
    public List<Pedidos_ItemDTO> listarPorPedido(Long pedidoId) { // Lista los ítems que componen un pedido para calcular totales y mostrar su detalle.
        return pedidosItemRepository.findByPedido_Id(pedidoId) // Obtiene los ítems asociados a ese pedido.
                .stream() // Convierte en flujo para transformar cada entidad.
                .map(item -> convertirEntidadADTO(item)) // Transforma cada entidad en su DTO.
                .collect(Collectors.toList()); // Reúne los DTOs en una lista y la devuelve.
    }

    // @Transactional(readOnly = true) porque solo lista ítems de un producto sin modificarlos.
    @Transactional(readOnly = true)
    public List<Pedidos_ItemDTO> listarPorProducto(String productoId) { // Lista los ítems vendidos de un producto para reportes o historial de ventas.
        return pedidosItemRepository.findByProducto_Id(productoId) // Obtiene los ítems vendidos de ese producto.
                .stream() // Convierte en flujo para transformar cada entidad.
                .map(item -> convertirEntidadADTO(item)) // Transforma cada entidad en su DTO.
                .collect(Collectors.toList()); // Reúne los DTOs en una lista y la devuelve.
    }

    // @Transactional porque crea un nuevo ítem de pedido en la base de datos.
    @Transactional
    public Pedidos_ItemDTO crear(Pedidos_ItemDTO dto) { // Crea un nuevo ítem de pedido a partir de los datos del DTO.
        Pedidos_Item item = new Pedidos_Item(); // Instancia una nueva entidad de ítem de pedido vacía.

        // Resuelve las relaciones ManyToOne: busca las entidades relacionadas por sus IDs y las asigna.
        Pedidos pedido = pedidosRepository.findById(dto.getPedidoId()) // Obtiene el pedido asociado por su ID.
                .orElseThrow(() -> new RuntimeException("Pedido no encontrado con id: " + dto.getPedidoId()));
        item.setPedido(pedido); // Asigna la entidad Pedidos a la relación del ítem.

        Productos producto = productosRepository.findById(dto.getProductoId()) // Obtiene el producto asociado por su ID.
                .orElseThrow(() -> new RuntimeException("Producto no encontrado con id: " + dto.getProductoId()));
        item.setProducto(producto); // Asigna la entidad Productos a la relación del ítem.

        if (dto.getInventarioId() != null) { // Si se envió un ID de inventario, resuelve la relación variante (opcional).
            Productos_Inventario inventario = productosInventarioRepository.findById(dto.getInventarioId()) // Obtiene el inventario asociado por su ID.
                    .orElseThrow(() -> new RuntimeException("Inventario no encontrado con id: " + dto.getInventarioId()));
            item.setInventario(inventario); // Asigna la entidad Productos_Inventario a la relación del ítem.
        }

        item.setNombreProducto(dto.getNombreProducto()); // Asigna el nombre del producto al momento de la compra.
        item.setTalla(dto.getTalla()); // Asigna la talla comprada (por ejemplo "M").
        item.setColor(dto.getColor()); // Asigna el color comprado (por ejemplo "Azul marea").
        item.setPrecioUnitario(dto.getPrecioUnitario()); // Asigna el precio unitario del producto al momento de la compra.
        item.setCantidad(dto.getCantidad()); // Asigna la cantidad comprada del producto.
        item.setSubtotalItem(dto.getSubtotalItem()); // Asigna el subtotal del ítem (precioUnitario * cantidad).

        Pedidos_Item itemGuardado = pedidosItemRepository.save(item); // Guarda la entidad en la base de datos y devuelve la entidad persistida.
        return convertirEntidadADTO(itemGuardado); // Convierte la entidad guardada en DTO y la devuelve.
    }

    // @Transactional porque modifica un ítem de pedido existente en la base de datos.
    @Transactional
    public Pedidos_ItemDTO actualizar(Long id, Pedidos_ItemDTO dto) { // Actualiza los datos de un ítem de pedido existente por su ID.
        Pedidos_Item item = pedidosItemRepository.findById(id) // Busca el ítem existente por su ID.
                .orElseThrow(() -> new RuntimeException("Ítem de pedido no encontrado con id: " + id)); // Si no existe, lanza una excepción.

        item.setCantidad(dto.getCantidad()); // Actualiza la cantidad de unidades con el valor recibido en el DTO.
        item.setPrecioUnitario(dto.getPrecioUnitario()); // Actualiza el precio unitario del producto.
        item.setSubtotalItem(dto.getSubtotalItem()); // Actualiza el subtotal del ítem.

        Pedidos_Item itemActualizado = pedidosItemRepository.save(item); // Persiste los cambios y devuelve la entidad actualizada.
        return convertirEntidadADTO(itemActualizado); // Convierte la entidad actualizada en DTO y la devuelve.
    }

    // @Transactional porque elimina un registro de la base de datos.
    @Transactional
    public void eliminar(Long id) { // Elimina un ítem de pedido de la base de datos por su ID.
        if (!pedidosItemRepository.existsById(id)) { // Verifica si el ítem existe antes de intentar borrarlo.
            throw new RuntimeException("Ítem de pedido no encontrado con id: " + id); // Si no existe, lanza una excepción informativa.
        }
        pedidosItemRepository.deleteById(id); // Borra el registro del ítem con ese ID de la base de datos.
    }

    // Método privado auxiliar que convierte una entidad Pedidos_Item en su DTO Pedidos_ItemDTO.
    private Pedidos_ItemDTO convertirEntidadADTO(Pedidos_Item item) {
        Pedidos_ItemDTO dto = new Pedidos_ItemDTO(); // Crea una instancia vacía del DTO.
        dto.setId(item.getId()); // Copia el ID de la entidad al DTO.
        dto.setPedidoId(item.getPedido().getId()); // Copia el ID del pedido relacionado al DTO.
        dto.setProductoId(item.getProducto().getId()); // Copia el ID del producto relacionado al DTO.
        if (item.getInventario() != null) { // Si el inventario relacionado existe, copia su ID al DTO.
            dto.setInventarioId(item.getInventario().getId()); // Copia el ID del inventario al DTO.
        }
        dto.setNombreProducto(item.getNombreProducto()); // Copia el nombre del producto al DTO.
        dto.setTalla(item.getTalla()); // Copia la talla comprada al DTO.
        dto.setColor(item.getColor()); // Copia el color comprado al DTO.
        dto.setPrecioUnitario(item.getPrecioUnitario()); // Copia el precio unitario al DTO.
        dto.setCantidad(item.getCantidad()); // Copia la cantidad comprada al DTO.
        dto.setSubtotalItem(item.getSubtotalItem()); // Copia el subtotal del ítem al DTO.
        return dto; // Devuelve el DTO poblado.
    }
}
