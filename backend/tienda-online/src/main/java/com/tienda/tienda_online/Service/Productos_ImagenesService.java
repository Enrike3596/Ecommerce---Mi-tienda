package com.tienda.tienda_online.Service; // Declara el paquete al que pertenece esta clase.

import com.tienda.tienda_online.Dtos.Productos_ImagenesDTO; // Importa el DTO que transporta los datos de imagen de producto.
import com.tienda.tienda_online.Entity.Productos; // Importa la entidad JPA de productos (relación muchos a uno).
import com.tienda.tienda_online.Entity.Productos_Imagenes; // Importa la entidad JPA de imágenes de producto.
import com.tienda.tienda_online.Repository.ProductosRepository; // Repositorio para resolver la relación producto.
import com.tienda.tienda_online.Repository.Productos_ImagenesRepository; // Importa el repositorio de Spring Data JPA para imágenes de producto.
import org.springframework.stereotype.Service; // Importa @Service para marcar esta clase como componente de lógica de negocio.
import org.springframework.transaction.annotation.Transactional; // Importa @Transactional para gestionar transacciones de base de datos.
import java.util.List; // Importa List para trabajar con colecciones.
import java.util.stream.Collectors; // Importa Collectors para transformar colecciones.

@Service // @Service indica a Spring que esta clase es un bean de servicio gestionado por el contenedor.
public class Productos_ImagenesService {

    private final Productos_ImagenesRepository productosImagenesRepository; // Repositorio para acceder a los datos de imágenes de producto.
    private final ProductosRepository productosRepository; // Repositorio para obtener la entidad Productos al asignar la relación.

    // Constructor que recibe ambos repositorios; Spring los inyecta automáticamente al crear el servicio.
    public Productos_ImagenesService(Productos_ImagenesRepository productosImagenesRepository, ProductosRepository productosRepository) {
        this.productosImagenesRepository = productosImagenesRepository; // Asigna el repositorio de imágenes al atributo de la clase.
        this.productosRepository = productosRepository; // Asigna el repositorio de productos al atributo de la clase.
    }

    // @Transactional(readOnly = true) porque solo lee imágenes sin modificarlas.
    @Transactional(readOnly = true)
    public List<Productos_ImagenesDTO> listarTodos() { // Devuelve una lista de DTOs con todas las imágenes de producto registradas.
        return productosImagenesRepository.findAll() // Obtiene todas las entidades de imagen de producto de la base de datos.
                .stream() // Convierte la lista en un flujo para transformar cada elemento.
                .map(imagen -> convertirEntidadADTO(imagen)) // Transforma cada entidad en su DTO equivalente.
                .collect(Collectors.toList()); // Reúne los DTOs en una lista y la devuelve.
    }

    // @Transactional(readOnly = true) porque solo consulta una imagen existente.
    @Transactional(readOnly = true)
    public Productos_ImagenesDTO buscarPorId(Long id) { // Busca una imagen de producto por su ID y devuelve su DTO.
        Productos_Imagenes imagen = productosImagenesRepository.findById(id) // Intenta obtener la imagen por su ID (devuelve Optional).
                .orElseThrow(() -> new RuntimeException("Imagen de producto no encontrada con id: " + id)); // Si no existe, lanza una excepción.
        return convertirEntidadADTO(imagen); // Convierte la entidad en DTO y la devuelve.
    }

    // @Transactional(readOnly = true) porque solo lista imágenes de un producto sin modificarlas.
    @Transactional(readOnly = true)
    public List<Productos_ImagenesDTO> listarPorProducto(String productoId) { // Lista las imágenes de un producto respetando el orden de visualización.
        return productosImagenesRepository.findByProducto_IdOrderByOrdenAsc(productoId) // Obtiene las imágenes del producto ordenadas por su orden de visualización.
                .stream() // Convierte en flujo para transformar cada entidad.
                .map(imagen -> convertirEntidadADTO(imagen)) // Transforma cada entidad en su DTO.
                .collect(Collectors.toList()); // Reúne los DTOs en una lista y la devuelve.
    }

    // @Transactional(readOnly = true) porque solo busca la imagen principal sin modificarla.
    @Transactional(readOnly = true)
    public Productos_ImagenesDTO obtenerImagenPrincipal(String productoId) { // Obtiene la imagen principal de un producto para mostrarla como portada.
        Productos_Imagenes imagen = productosImagenesRepository.findFirstByProducto_IdAndEsPrincipalTrueOrderByOrdenAsc(productoId) // Busca la primera imagen principal del producto ordenada por orden.
                .orElseThrow(() -> new RuntimeException("No se encontró imagen principal para el producto: " + productoId)); // Si no existe, lanza una excepción.
        return convertirEntidadADTO(imagen); // Convierte la entidad en DTO y la devuelve.
    }

    // @Transactional porque crea una nueva imagen de producto en la base de datos.
    @Transactional
    public Productos_ImagenesDTO crear(Productos_ImagenesDTO dto) { // Crea una nueva imagen de producto a partir de los datos del DTO.
        Productos_Imagenes imagen = new Productos_Imagenes(); // Instancia una nueva entidad de imagen de producto vacía.

        // Resuelve la relación: busca el producto padre por su ID y lo asigna a la entidad (ManyToOne).
        Productos producto = productosRepository.findById(dto.getProductoId()) // Obtiene el producto asociado por su ID.
                .orElseThrow(() -> new RuntimeException("Producto no encontrado con id: " + dto.getProductoId()));
        imagen.setProducto(producto); // Asigna la entidad Productos a la relación muchos a uno de la imagen.

        imagen.setUrl(dto.getUrl()); // Asigna la URL o ruta donde se almacena la imagen.
        imagen.setOrden(dto.getOrden() != null ? dto.getOrden() : 0); // Asigna el orden de visualización; si es null, usa 0.
        imagen.setEsPrincipal(dto.getEsPrincipal() != null ? dto.getEsPrincipal() : false); // Asigna si es la imagen principal; si es null, usa false.

        Productos_Imagenes imagenGuardada = productosImagenesRepository.save(imagen); // Guarda la entidad en la base de datos y devuelve la entidad persistida.
        return convertirEntidadADTO(imagenGuardada); // Convierte la entidad guardada en DTO y la devuelve.
    }

    // @Transactional porque modifica una imagen de producto existente en la base de datos.
    @Transactional
    public Productos_ImagenesDTO actualizar(Long id, Productos_ImagenesDTO dto) { // Actualiza los datos de una imagen de producto existente por su ID.
        Productos_Imagenes imagen = productosImagenesRepository.findById(id) // Busca la imagen existente por su ID.
                .orElseThrow(() -> new RuntimeException("Imagen de producto no encontrada con id: " + id)); // Si no existe, lanza una excepción.

        imagen.setUrl(dto.getUrl()); // Actualiza la URL de la imagen con el valor recibido en el DTO.
        imagen.setOrden(dto.getOrden()); // Actualiza el orden de visualización de la imagen.
        imagen.setEsPrincipal(dto.getEsPrincipal()); // Actualiza si es la imagen principal del producto.

        Productos_Imagenes imagenActualizada = productosImagenesRepository.save(imagen); // Persiste los cambios y devuelve la entidad actualizada.
        return convertirEntidadADTO(imagenActualizada); // Convierte la entidad actualizada en DTO y la devuelve.
    }

    // @Transactional porque elimina un registro de la base de datos.
    @Transactional
    public void eliminar(Long id) { // Elimina una imagen de producto de la base de datos por su ID.
        if (!productosImagenesRepository.existsById(id)) { // Verifica si la imagen existe antes de intentar borrarla.
            throw new RuntimeException("Imagen de producto no encontrada con id: " + id); // Si no existe, lanza una excepción informativa.
        }
        productosImagenesRepository.deleteById(id); // Borra el registro de la imagen con ese ID de la base de datos.
    }

    // Método privado auxiliar que convierte una entidad Productos_Imagenes en su DTO Productos_ImagenesDTO.
    private Productos_ImagenesDTO convertirEntidadADTO(Productos_Imagenes imagen) {
        Productos_ImagenesDTO dto = new Productos_ImagenesDTO(); // Crea una instancia vacía del DTO.
        dto.setId(imagen.getId()); // Copia el ID de la entidad al DTO.
        dto.setProductoId(imagen.getProducto().getId()); // Copia el ID del producto relacionado al DTO.
        dto.setUrl(imagen.getUrl()); // Copia la URL de la imagen al DTO.
        dto.setOrden(imagen.getOrden()); // Copia el orden de visualización al DTO.
        dto.setEsPrincipal(imagen.getEsPrincipal()); // Copia si es imagen principal al DTO.
        return dto; // Devuelve el DTO poblado.
    }
}
