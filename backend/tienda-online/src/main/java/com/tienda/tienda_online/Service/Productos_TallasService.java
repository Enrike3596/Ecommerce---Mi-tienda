package com.tienda.tienda_online.Service; // Declara el paquete al que pertenece esta clase.

import com.tienda.tienda_online.Dtos.Productos_TallasDTO; // Importa el DTO que transporta los datos de talla de producto.
import com.tienda.tienda_online.Entity.Productos; // Importa la entidad JPA de productos (relación muchos a uno).
import com.tienda.tienda_online.Entity.Productos_Tallas; // Importa la entidad JPA de tallas de producto.
import com.tienda.tienda_online.Repository.ProductosRepository; // Importa el repositorio de productos para resolver la relación.
import com.tienda.tienda_online.Repository.Productos_TallasRepository; // Importa el repositorio de Spring Data JPA para tallas de producto.
import org.springframework.stereotype.Service; // Importa @Service para marcar esta clase como componente de lógica de negocio.
import org.springframework.transaction.annotation.Transactional; // Importa @Transactional para gestionar transacciones de base de datos.
import java.util.List; // Importa List para trabajar con colecciones.
import java.util.stream.Collectors; // Importa Collectors para transformar colecciones.

@Service // @Service indica a Spring que esta clase es un bean de servicio gestionado por el contenedor.
public class Productos_TallasService {

    private final Productos_TallasRepository productosTallasRepository; // Repositorio para acceder a los datos de tallas de producto.
    private final ProductosRepository productosRepository; // Repositorio para obtener la entidad Productos al asignar la relación.

    // Constructor que recibe ambos repositorios; Spring los inyecta automáticamente al crear el servicio.
    public Productos_TallasService(Productos_TallasRepository productosTallasRepository, ProductosRepository productosRepository) {
        this.productosTallasRepository = productosTallasRepository; // Asigna el repositorio de tallas al atributo de la clase.
        this.productosRepository = productosRepository; // Asigna el repositorio de productos al atributo de la clase.
    }

    // @Transactional(readOnly = true) porque solo lee tallas sin modificarlas.
    @Transactional(readOnly = true)
    public List<Productos_TallasDTO> listarTodos() { // Devuelve una lista de DTOs con todas las tallas de producto registradas.
        return productosTallasRepository.findAll() // Obtiene todas las entidades de talla de producto de la base de datos.
                .stream() // Convierte la lista en un flujo para transformar cada elemento.
                .map(talla -> convertirEntidadADTO(talla)) // Transforma cada entidad en su DTO equivalente.
                .collect(Collectors.toList()); // Reúne los DTOs en una lista y la devuelve.
    }

    // @Transactional(readOnly = true) porque solo consulta una talla existente.
    @Transactional(readOnly = true)
    public Productos_TallasDTO buscarPorId(Long id) { // Busca una talla de producto por su ID y devuelve su DTO.
        Productos_Tallas talla = productosTallasRepository.findById(id) // Intenta obtener la talla por su ID (devuelve Optional).
                .orElseThrow(() -> new RuntimeException("Talla de producto no encontrada con id: " + id)); // Si no existe, lanza una excepción.
        return convertirEntidadADTO(talla); // Convierte la entidad en DTO y la devuelve.
    }

    // @Transactional(readOnly = true) porque solo lista tallas de un producto sin modificarlas.
    @Transactional(readOnly = true)
    public List<Productos_TallasDTO> listarPorProducto(String productoId) { // Lista las tallas disponibles de un producto en el orden configurado.
        return productosTallasRepository.findByProducto_IdOrderByOrdenAsc(productoId) // Obtiene las tallas del producto ordenadas por su orden de visualización.
                .stream() // Convierte en flujo para transformar cada entidad.
                .map(talla -> convertirEntidadADTO(talla)) // Transforma cada entidad en su DTO.
                .collect(Collectors.toList()); // Reúne los DTOs en una lista y la devuelve.
    }

    // @Transactional(readOnly = true) porque solo busca una talla específica sin modificarla.
    @Transactional(readOnly = true)
    public Productos_TallasDTO buscarPorProductoYTalla(String productoId, String talla) { // Busca una talla específica de un producto sin distinguir mayúsculas ni minúsculas.
        Productos_Tallas tallaEntity = productosTallasRepository.findByProducto_IdAndTallaIgnoreCase(productoId, talla) // Consulta la talla del producto ignorando mayúsculas/minúsculas.
                .orElseThrow(() -> new RuntimeException("Talla no encontrada para el producto: " + productoId + " y talla: " + talla)); // Si no existe, lanza una excepción.
        return convertirEntidadADTO(tallaEntity); // Convierte la entidad en DTO y la devuelve.
    }

    // @Transactional porque crea una nueva talla de producto en la base de datos.
    @Transactional
    public Productos_TallasDTO crear(Productos_TallasDTO dto) { // Crea una nueva talla de producto a partir de los datos del DTO.
        Productos_Tallas talla = new Productos_Tallas(); // Instancia una nueva entidad de talla de producto vacía.

        // Resuelve la relación: busca el producto padre por su ID y lo asigna a la entidad (ManyToOne).
        Productos producto = productosRepository.findById(dto.getProductoId()) // Obtiene el producto asociado por su ID.
                .orElseThrow(() -> new RuntimeException("Producto no encontrado con id: " + dto.getProductoId())); // Si no existe, lanza excepción.
        talla.setProducto(producto); // Asigna la entidad Productos a la relación muchos a uno de la talla.

        talla.setTalla(dto.getTalla()); // Asigna el valor de la talla (por ejemplo "S", "M", "L", "XL").
        talla.setOrden(dto.getOrden() != null ? dto.getOrden() : 0); // Asigna el orden de visualización; si es null, usa 0.

        Productos_Tallas tallaGuardada = productosTallasRepository.save(talla); // Guarda la entidad en la base de datos y devuelve la entidad persistida.
        return convertirEntidadADTO(tallaGuardada); // Convierte la entidad guardada en DTO y la devuelve.
    }

    // @Transactional porque modifica una talla de producto existente en la base de datos.
    @Transactional
    public Productos_TallasDTO actualizar(Long id, Productos_TallasDTO dto) { // Actualiza los datos de una talla de producto existente por su ID.
        Productos_Tallas talla = productosTallasRepository.findById(id) // Busca la talla existente por su ID.
                .orElseThrow(() -> new RuntimeException("Talla de producto no encontrada con id: " + id)); // Si no existe, lanza una excepción.

        talla.setTalla(dto.getTalla()); // Actualiza el valor de la talla con el valor recibido en el DTO.
        talla.setOrden(dto.getOrden()); // Actualiza el orden de visualización de la talla.

        Productos_Tallas tallaActualizada = productosTallasRepository.save(talla); // Persiste los cambios y devuelve la entidad actualizada.
        return convertirEntidadADTO(tallaActualizada); // Convierte la entidad actualizada en DTO y la devuelve.
    }

    // @Transactional porque elimina un registro de la base de datos.
    @Transactional
    public void eliminar(Long id) { // Elimina una talla de producto de la base de datos por su ID.
        if (!productosTallasRepository.existsById(id)) { // Verifica si la talla existe antes de intentar borrarla.
            throw new RuntimeException("Talla de producto no encontrada con id: " + id); // Si no existe, lanza una excepción informativa.
        }
        productosTallasRepository.deleteById(id); // Borra el registro de la talla con ese ID de la base de datos.
    }

    // Método privado auxiliar que convierte una entidad Productos_Tallas en su DTO Productos_TallasDTO.
    private Productos_TallasDTO convertirEntidadADTO(Productos_Tallas talla) {
        Productos_TallasDTO dto = new Productos_TallasDTO(); // Crea una instancia vacía del DTO.
        dto.setId(talla.getId()); // Copia el ID de la entidad al DTO.
        dto.setProductoId(talla.getProducto().getId()); // Copia el ID del producto relacionado al DTO.
        dto.setTalla(talla.getTalla()); // Copia el valor de la talla al DTO.
        dto.setOrden(talla.getOrden()); // Copia el orden de visualización al DTO.
        return dto; // Devuelve el DTO poblado.
    }
}
