package com.tienda.tienda_online.Service; // Declara el paquete al que pertenece esta clase.

import com.tienda.tienda_online.Dtos.Producto_ColoresDTO; // Importa el DTO que transporta los datos de color de producto.
import com.tienda.tienda_online.Entity.Producto_Colores; // Importa la entidad JPA de colores de producto.
import com.tienda.tienda_online.Entity.Productos; // Importa la entidad JPA de productos (relación muchos a uno).
import com.tienda.tienda_online.Repository.Producto_ColoresRepository; // Importa el repositorio de Spring Data JPA para colores de producto.
import com.tienda.tienda_online.Repository.ProductosRepository; // Importa el repositorio de productos para resolver la relación producto.
import org.springframework.stereotype.Service; // Importa @Service para marcar esta clase como componente de lógica de negocio.
import org.springframework.transaction.annotation.Transactional; // Importa @Transactional para gestionar transacciones de base de datos.
import java.util.List; // Importa List para trabajar con colecciones.
import java.util.stream.Collectors; // Importa Collectors para transformar colecciones.

@Service // @Service indica a Spring que esta clase es un bean de servicio gestionado por el contenedor.
public class Producto_ColoresService {

    private final Producto_ColoresRepository productoColoresRepository; // Repositorio para acceder a los datos de colores de producto.
    private final ProductosRepository productosRepository; // Repositorio para obtener la entidad Productos al asignar la relación.

    // Constructor que recibe ambos repositorios; Spring los inyecta automáticamente al crear el servicio.
    public Producto_ColoresService(Producto_ColoresRepository productoColoresRepository, ProductosRepository productosRepository) {
        this.productoColoresRepository = productoColoresRepository; // Asigna el repositorio de colores al atributo de la clase.
        this.productosRepository = productosRepository; // Asigna el repositorio de productos al atributo de la clase.
    }

    // @Transactional(readOnly = true) porque solo lee colores sin modificarlos.
    @Transactional(readOnly = true)
    public List<Producto_ColoresDTO> listarTodos() { // Devuelve una lista de DTOs con todos los colores de producto registrados.
        return productoColoresRepository.findAll() // Obtiene todas las entidades de color de producto de la base de datos.
                .stream() // Convierte la lista en un flujo para transformar cada elemento.
                .map(color -> convertirEntidadADTO(color)) // Transforma cada entidad en su DTO equivalente.
                .collect(Collectors.toList()); // Reúne los DTOs en una lista y la devuelve.
    }

    // @Transactional(readOnly = true) porque solo consulta un color existente.
    @Transactional(readOnly = true)
    public Producto_ColoresDTO buscarPorId(Long id) { // Busca un color de producto por su ID y devuelve su DTO.
        Producto_Colores color = productoColoresRepository.findById(id) // Intenta obtener el color por su ID (devuelve Optional).
                .orElseThrow(() -> new RuntimeException("Color de producto no encontrado con id: " + id)); // Si no existe, lanza una excepción.
        return convertirEntidadADTO(color); // Convierte la entidad en DTO y la devuelve.
    }

    // @Transactional(readOnly = true) porque solo lista colores de un producto sin modificarlos.
    @Transactional(readOnly = true)
    public List<Producto_ColoresDTO> listarPorProducto(String productoId) { // Lista los colores disponibles de un producto ordenados para el selector.
        return productoColoresRepository.findByProducto_IdOrderByOrdenAsc(productoId) // Obtiene los colores del producto ordenados por su orden de visualización.
                .stream() // Convierte en flujo para transformar cada entidad.
                .map(color -> convertirEntidadADTO(color)) // Transforma cada entidad en su DTO.
                .collect(Collectors.toList()); // Reúne los DTOs en una lista y la devuelve.
    }

    // @Transactional porque crea un nuevo color de producto en la base de datos.
    @Transactional
    public Producto_ColoresDTO crear(Producto_ColoresDTO dto) { // Crea un nuevo color de producto a partir de los datos del DTO.
        Producto_Colores color = new Producto_Colores(); // Instancia una nueva entidad de color de producto vacía.

        // Resuelve la relación: busca el producto padre por su ID y lo asigna a la entidad (ManyToOne).
        Productos producto = productosRepository.findById(dto.getProductoId()) // Obtiene el producto asociado por su ID.
                .orElseThrow(() -> new RuntimeException("Producto no encontrado con id: " + dto.getProductoId())); // Si no existe, lanza excepción.
        color.setProducto(producto); // Asigna la entidad Productos a la relación muchos a uno del color.

        color.setNombre(dto.getNombre()); // Asigna el nombre del color (por ejemplo "Rojo", "Azul").
        color.setCodigoHex(dto.getCodigoHex()); // Asigna el código hexadecimal del color (por ejemplo "#FF0000").
        color.setOrden(dto.getOrden() != null ? dto.getOrden() : 0); // Asigna el orden de visualización; si es null, usa 0.

        Producto_Colores colorGuardado = productoColoresRepository.save(color); // Guarda la entidad en la base de datos y devuelve la entidad persistida.
        return convertirEntidadADTO(colorGuardado); // Convierte la entidad guardada en DTO y la devuelve.
    }

    // @Transactional porque modifica un color de producto existente en la base de datos.
    @Transactional
    public Producto_ColoresDTO actualizar(Long id, Producto_ColoresDTO dto) { // Actualiza los datos de un color de producto existente por su ID.
        Producto_Colores color = productoColoresRepository.findById(id) // Busca el color existente por su ID.
                .orElseThrow(() -> new RuntimeException("Color de producto no encontrado con id: " + id)); // Si no existe, lanza una excepción.

        color.setNombre(dto.getNombre()); // Actualiza el nombre del color con el valor recibido en el DTO.
        color.setCodigoHex(dto.getCodigoHex()); // Actualiza el código hexadecimal del color.
        color.setOrden(dto.getOrden()); // Actualiza el orden de visualización del color.

        Producto_Colores colorActualizado = productoColoresRepository.save(color); // Persiste los cambios y devuelve la entidad actualizada.
        return convertirEntidadADTO(colorActualizado); // Convierte la entidad actualizada en DTO y la devuelve.
    }

    // @Transactional porque elimina un registro de la base de datos.
    @Transactional
    public void eliminar(Long id) { // Elimina un color de producto de la base de datos por su ID.
        if (!productoColoresRepository.existsById(id)) { // Verifica si el color existe antes de intentar borrarlo.
            throw new RuntimeException("Color de producto no encontrado con id: " + id); // Si no existe, lanza una excepción informativa.
        }
        productoColoresRepository.deleteById(id); // Borra el registro del color con ese ID de la base de datos.
    }

    // Método privado auxiliar que convierte una entidad Producto_Colores en su DTO Producto_ColoresDTO.
    private Producto_ColoresDTO convertirEntidadADTO(Producto_Colores color) {
        Producto_ColoresDTO dto = new Producto_ColoresDTO(); // Crea una instancia vacía del DTO.
        dto.setId(color.getId()); // Copia el ID de la entidad al DTO.
        dto.setProductoId(color.getProducto().getId()); // Copia el ID del producto relacionado al DTO.
        dto.setNombre(color.getNombre()); // Copia el nombre del color al DTO.
        dto.setCodigoHex(color.getCodigoHex()); // Copia el código hexadecimal del color al DTO.
        dto.setOrden(color.getOrden()); // Copia el orden de visualización al DTO.
        return dto; // Devuelve el DTO poblado.
    }
}
