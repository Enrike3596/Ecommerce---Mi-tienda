package com.tienda.tienda_online.Service; // Declara el paquete al que pertenece esta clase.

import com.tienda.tienda_online.Dtos.ProductosDTO; // Importa el DTO que transporta los datos del producto entre cliente y backend.
import com.tienda.tienda_online.Entity.Productos; // Importa la entidad JPA que representa la tabla "productos".
import com.tienda.tienda_online.Repository.ProductosRepository; // Importa el repositorio de Spring Data JPA para productos.
import org.springframework.stereotype.Service; // Importa @Service para marcar esta clase como componente de lógica de negocio.
import org.springframework.transaction.annotation.Transactional; // Importa @Transactional para gestionar transacciones de base de datos.
import java.util.List; // Importa List para trabajar con colecciones.
import java.util.stream.Collectors; // Importa Collectors para transformar colecciones.

@Service // @Service indica a Spring que esta clase es un bean de servicio gestionado por el contenedor.
public class ProductosService {

    private final ProductosRepository productosRepository; // Atributo final con la referencia al repositorio de productos.

    // Constructor que recibe el repositorio; Spring lo inyecta automáticamente al crear el servicio.
    public ProductosService(ProductosRepository productosRepository) {
        this.productosRepository = productosRepository; // Asigna el repositorio inyectado al atributo de la clase.
    }

    // @Transactional(readOnly = true) porque solo lee productos sin modificarlos.
    @Transactional(readOnly = true)
    public List<ProductosDTO> listarTodos() { // Devuelve una lista de DTOs con todos los productos registrados.
        return productosRepository.findAll() // Obtiene todas las entidades de producto de la base de datos.
                .stream() // Convierte la lista en un flujo para transformar cada elemento.
                .map(producto -> convertirEntidadADTO(producto)) // Transforma cada entidad en su DTO equivalente.
                .collect(Collectors.toList()); // Reúne los DTOs en una lista y la devuelve.
    }

    // @Transactional(readOnly = true) porque solo consulta un producto existente.
    @Transactional(readOnly = true)
    public ProductosDTO buscarPorId(String id) { // Busca un producto por su ID (String) y devuelve su DTO.
        Productos producto = productosRepository.findById(id) // Intenta obtener el producto por su ID (devuelve Optional).
                .orElseThrow(() -> new RuntimeException("Producto no encontrado con id: " + id)); // Si no existe, lanza una excepción.
        return convertirEntidadADTO(producto); // Convierte la entidad en DTO y la devuelve.
    }

    // @Transactional(readOnly = true) porque solo lista productos activos sin modificarlos.
    @Transactional(readOnly = true)
    public List<ProductosDTO> listarActivos() { // Lista los productos activos ordenados alfabéticamente para la tienda.
        return productosRepository.findByActivoTrueOrderByNombreAsc() // Obtiene productos activos ordenados por nombre.
                .stream() // Convierte en flujo para transformar cada entidad.
                .map(producto -> convertirEntidadADTO(producto)) // Transforma cada entidad en su DTO.
                .collect(Collectors.toList()); // Reúne los DTOs en una lista y la devuelve.
    }

    // @Transactional(readOnly = true) porque solo lista productos de una categoría sin modificarlos.
    @Transactional(readOnly = true)
    public List<ProductosDTO> listarPorCategoria(String categoriaId) { // Lista los productos activos que pertenecen a una categoría específica.
        return productosRepository.findByCategoria_IdAndActivoTrue(categoriaId) // Obtiene productos activos de esa categoría.
                .stream() // Convierte en flujo para transformar cada entidad.
                .map(producto -> convertirEntidadADTO(producto)) // Transforma cada entidad en su DTO.
                .collect(Collectors.toList()); // Reúne los DTOs en una lista y la devuelve.
    }

    // @Transactional(readOnly = true) porque solo lista productos destacados sin modificarlos.
    @Transactional(readOnly = true)
    public List<ProductosDTO> listarDestacados() { // Lista productos activos marcados como destacados para la portada.
        return productosRepository.findByDestacadoTrueAndActivoTrue() // Obtiene productos activos y destacados.
                .stream() // Convierte en flujo para transformar cada entidad.
                .map(producto -> convertirEntidadADTO(producto)) // Transforma cada entidad en su DTO.
                .collect(Collectors.toList()); // Reúne los DTOs en una lista y la devuelve.
    }

    // @Transactional(readOnly = true) porque solo lista productos nuevos sin modificarlos.
    @Transactional(readOnly = true)
    public List<ProductosDTO> listarNuevos() { // Lista productos activos marcados como novedades.
        return productosRepository.findByEsNuevoTrueAndActivoTrue() // Obtiene productos activos marcados como nuevos.
                .stream() // Convierte en flujo para transformar cada entidad.
                .map(producto -> convertirEntidadADTO(producto)) // Transforma cada entidad en su DTO.
                .collect(Collectors.toList()); // Reúne los DTOs en una lista y la devuelve.
    }

    // @Transactional porque crea un nuevo producto en la base de datos.
    @Transactional
    public ProductosDTO crear(ProductosDTO dto) { // Crea un nuevo producto a partir de los datos del DTO.
        Productos producto = new Productos(); // Instancia una nueva entidad de producto vacía.
        producto.setId(dto.getId()); // Asigna el ID del producto (código único, por ejemplo "camiseta-costa").
        producto.setNombre(dto.getNombre()); // Asigna el nombre comercial del producto.
        producto.setDescripcion(dto.getDescripcion()); // Asigna la descripción detallada del producto.
        producto.setPrecio(dto.getPrecio()); // Asigna el precio de venta en pesos colombianos.
        producto.setPrecioReferencia(dto.getPrecioReferencia()); // Asigna el precio de referencia (tachado, opcional).
        producto.setMaterial(dto.getMaterial()); // Asigna el material del producto (opcional).
        producto.setDetalles(dto.getDetalles()); // Asigna el arreglo de detalles/características del producto.
        producto.setRating(dto.getRating() != null ? dto.getRating() : java.math.BigDecimal.ZERO); // Asigna el calificación promedio; si es null, usa 0.00.
        producto.setTotalResenas(dto.getTotalResenas() != null ? dto.getTotalResenas() : 0); // Asigna el total de reseñas; si es null, usa 0.
        producto.setEsNuevo(dto.getEsNuevo() != null ? dto.getEsNuevo() : false); // Asigna si es novedad; si es null, usa false.
        producto.setDestacado(dto.getDestacado() != null ? dto.getDestacado() : false); // Asigna si es destacado; si es null, usa false.
        producto.setBadge(dto.getBadge()); // Asigna la etiqueta promocional opcional.
        producto.setActivo(dto.getActivo() != null ? dto.getActivo() : true); // Asigna si está activo; si es null, usa true por defecto.
        // Nota: la categoría se asignaría mediante su entidad; aquí se omite por simplicidad de mapeo de ID.

        Productos productoGuardado = productosRepository.save(producto); // Guarda la entidad en la base de datos y devuelve la entidad persistida.
        return convertirEntidadADTO(productoGuardado); // Convierte la entidad guardada en DTO y la devuelve.
    }

    // @Transactional porque modifica un producto existente en la base de datos.
    @Transactional
    public ProductosDTO actualizar(String id, ProductosDTO dto) { // Actualiza los datos de un producto existente identificado por su ID.
        Productos producto = productosRepository.findById(id) // Busca el producto existente por su ID.
                .orElseThrow(() -> new RuntimeException("Producto no encontrado con id: " + id)); // Si no existe, lanza una excepción.

        producto.setNombre(dto.getNombre()); // Actualiza el nombre con el valor recibido en el DTO.
        producto.setDescripcion(dto.getDescripcion()); // Actualiza la descripción con el valor recibido en el DTO.
        producto.setPrecio(dto.getPrecio()); // Actualiza el precio de venta.
        producto.setPrecioReferencia(dto.getPrecioReferencia()); // Actualiza el precio de referencia.
        producto.setMaterial(dto.getMaterial()); // Actualiza el material.
        producto.setDetalles(dto.getDetalles()); // Actualiza el arreglo de detalles.
        producto.setRating(dto.getRating()); // Actualiza la calificación promedio.
        producto.setTotalResenas(dto.getTotalResenas()); // Actualiza el total de reseñas.
        producto.setEsNuevo(dto.getEsNuevo()); // Actualiza si es novedad.
        producto.setDestacado(dto.getDestacado()); // Actualiza si es destacado.
        producto.setBadge(dto.getBadge()); // Actualiza la etiqueta promocional.
        producto.setActivo(dto.getActivo()); // Actualiza si el producto está activo o inactivo.

        Productos productoActualizado = productosRepository.save(producto); // Persiste los cambios y devuelve la entidad actualizada.
        return convertirEntidadADTO(productoActualizado); // Convierte la entidad actualizada en DTO y la devuelve.
    }

    // @Transactional porque elimina un registro de la base de datos.
    @Transactional
    public void eliminar(String id) { // Elimina un producto de la base de datos por su ID.
        if (!productosRepository.existsById(id)) { // Verifica si el producto existe antes de intentar borrarlo.
            throw new RuntimeException("Producto no encontrado con id: " + id); // Si no existe, lanza una excepción informativa.
        }
        productosRepository.deleteById(id); // Borra el registro del producto con ese ID de la base de datos.
    }

    // Método privado auxiliar que convierte una entidad Productos en su DTO ProductosDTO.
    private ProductosDTO convertirEntidadADTO(Productos producto) {
        ProductosDTO dto = new ProductosDTO(); // Crea una instancia vacía del DTO.
        dto.setId(producto.getId()); // Copia el ID de la entidad al DTO.
        dto.setNombre(producto.getNombre()); // Copia el nombre de la entidad al DTO.
        dto.setDescripcion(producto.getDescripcion()); // Copia la descripción de la entidad al DTO.
        dto.setPrecio(producto.getPrecio()); // Copia el precio de la entidad al DTO.
        dto.setPrecioReferencia(producto.getPrecioReferencia()); // Copia el precio de referencia al DTO.
        dto.setMaterial(producto.getMaterial()); // Copia el material de la entidad al DTO.
        dto.setDetalles(producto.getDetalles()); // Copia el arreglo de detalles al DTO.
        dto.setRating(producto.getRating()); // Copia la calificación promedio al DTO.
        dto.setTotalResenas(producto.getTotalResenas()); // Copia el total de reseñas al DTO.
        dto.setEsNuevo(producto.getEsNuevo()); // Copia si es novedad al DTO.
        dto.setDestacado(producto.getDestacado()); // Copia si es destacado al DTO.
        dto.setBadge(producto.getBadge()); // Copia la etiqueta promocional al DTO.
        dto.setActivo(producto.getActivo()); // Copia si el producto está activo al DTO.
        dto.setCreadoEn(producto.getCreadoEn()); // Copia la fecha de creación al DTO.
        dto.setActualizadoEn(producto.getActualizadoEn()); // Copia la fecha de última actualización al DTO.
        return dto; // Devuelve el DTO poblado.
    }
}
