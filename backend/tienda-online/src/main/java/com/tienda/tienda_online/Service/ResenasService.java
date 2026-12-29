package com.tienda.tienda_online.Service; // Declara el paquete al que pertenece esta clase.

import com.tienda.tienda_online.Dtos.ResenasDTO; // Importa el DTO que transporta los datos de reseña de producto.
import com.tienda.tienda_online.Entity.Productos; // Importa la entidad JPA de productos (relación muchos a uno).
import com.tienda.tienda_online.Entity.Resenas; // Importa la entidad JPA de reseñas de producto.
import com.tienda.tienda_online.Entity.Usuarios; // Importa la entidad JPA de usuarios (relación muchos a uno).
import com.tienda.tienda_online.Repository.ProductosRepository; // Repositorio para resolver la relación producto.
import com.tienda.tienda_online.Repository.ResenasRepository; // Importa el repositorio de Spring Data JPA para reseñas.
import com.tienda.tienda_online.Repository.UsuariosRepository; // Repositorio para resolver la relación usuario.
import org.springframework.stereotype.Service; // Importa @Service para marcar esta clase como componente de lógica de negocio.
import org.springframework.transaction.annotation.Transactional; // Importa @Transactional para gestionar transacciones de base de datos.
import java.util.List; // Importa List para trabajar con colecciones.
import java.util.stream.Collectors; // Importa Collectors para transformar colecciones.

@Service // @Service indica a Spring que esta clase es un bean de servicio gestionado por el contenedor.
public class ResenasService {

    private final ResenasRepository resenasRepository; // Repositorio para acceder a los datos de reseñas.
    private final ProductosRepository productosRepository; // Repositorio para obtener la entidad Productos al asignar la relación.
    private final UsuariosRepository usuariosRepository; // Repositorio para obtener la entidad Usuarios al asignar la relación.

    // Constructor que recibe los 3 repositorios; Spring los inyecta automáticamente al crear el servicio.
    public ResenasService(ResenasRepository resenasRepository, ProductosRepository productosRepository, UsuariosRepository usuariosRepository) {
        this.resenasRepository = resenasRepository; // Asigna el repositorio de reseñas al atributo de la clase.
        this.productosRepository = productosRepository; // Asigna el repositorio de productos al atributo de la clase.
        this.usuariosRepository = usuariosRepository; // Asigna el repositorio de usuarios al atributo de la clase.
    }

    // @Transactional(readOnly = true) porque solo lee reseñas sin modificarlas.
    @Transactional(readOnly = true)
    public List<ResenasDTO> listarTodos() { // Devuelve una lista de DTOs con todas las reseñas registradas.
        return resenasRepository.findAll() // Obtiene todas las entidades de reseña de la base de datos.
                .stream() // Convierte la lista en un flujo para transformar cada elemento.
                .map(resena -> convertirEntidadADTO(resena)) // Transforma cada entidad en su DTO equivalente.
                .collect(Collectors.toList()); // Reúne los DTOs en una lista y la devuelve.
    }

    // @Transactional(readOnly = true) porque solo consulta una reseña existente.
    @Transactional(readOnly = true)
    public ResenasDTO buscarPorId(Long id) { // Busca una reseña por su ID y devuelve su DTO.
        Resenas resena = resenasRepository.findById(id) // Intenta obtener la reseña por su ID (devuelve Optional).
                .orElseThrow(() -> new RuntimeException("Reseña no encontrada con id: " + id)); // Si no existe, lanza una excepción.
        return convertirEntidadADTO(resena); // Convierte la entidad en DTO y la devuelve.
    }

    // @Transactional(readOnly = true) porque solo lista reseñas de un producto sin modificarlas.
    @Transactional(readOnly = true)
    public List<ResenasDTO> listarPorProducto(String productoId) { // Lista las reseñas de un producto de la más reciente a la más antigua.
        return resenasRepository.findByProducto_IdOrderByCreadoEnDesc(productoId) // Obtiene las reseñas del producto ordenadas por fecha de creación descendente.
                .stream() // Convierte en flujo para transformar cada entidad.
                .map(resena -> convertirEntidadADTO(resena)) // Transforma cada entidad en su DTO.
                .collect(Collectors.toList()); // Reúne los DTOs en una lista y la devuelve.
    }

    // @Transactional(readOnly = true) porque solo lista reseñas verificadas sin modificarlas.
    @Transactional(readOnly = true)
    public List<ResenasDTO> listarVerificadasPorProducto(String productoId) { // Lista solo las reseñas verificadas de un producto, de la más reciente a la más antigua.
        return resenasRepository.findByProducto_IdAndVerificadaTrueOrderByCreadoEnDesc(productoId) // Obtiene reseñas verificadas del producto ordenadas por fecha descendente.
                .stream() // Convierte en flujo para transformar cada entidad.
                .map(resena -> convertirEntidadADTO(resena)) // Transforma cada entidad en su DTO.
                .collect(Collectors.toList()); // Reúne los DTOs en una lista y la devuelve.
    }

    // @Transactional porque crea una nueva reseña en la base de datos.
    @Transactional
    public ResenasDTO crear(ResenasDTO dto) { // Crea una nueva reseña a partir de los datos del DTO.
        Resenas resena = new Resenas(); // Instancia una nueva entidad de reseña vacía.

        // Resuelve las relaciones ManyToOne: busca las entidades relacionadas por sus IDs y las asigna.
        Productos producto = productosRepository.findById(dto.getProductoId()) // Obtiene el producto asociado por su ID.
                .orElseThrow(() -> new RuntimeException("Producto no encontrado con id: " + dto.getProductoId()));
        resena.setProducto(producto); // Asigna la entidad Productos a la relación de la reseña.

        if (dto.getUsuarioId() != null) { // Si se envió un ID de usuario, resuelve la relación usuario (opcional).
            Usuarios usuario = usuariosRepository.findById(dto.getUsuarioId()) // Obtiene el usuario asociado por su ID.
                    .orElseThrow(() -> new RuntimeException("Usuario no encontrado con id: " + dto.getUsuarioId()));
            resena.setUsuario(usuario); // Asigna la entidad Usuarios a la relación de la reseña.
        }

        resena.setNombre(dto.getNombre()); // Asigna el nombre con el que se muestra la reseña.
        resena.setUbicacion(dto.getUbicacion()); // Asigna la ciudad o ubicación del autor (opcional).
        resena.setCalificacion(dto.getCalificacion()); // Asigna la calificación de la reseña (entre 1 y 5 estrellas).
        resena.setComentario(dto.getComentario()); // Asigna el comentario escrito por el usuario.
        resena.setVerificada(dto.getVerificada() != null ? dto.getVerificada() : false); // Asigna si la reseña está verificada; si es null, usa false.

        Resenas resenaGuardada = resenasRepository.save(resena); // Guarda la entidad en la base de datos y devuelve la entidad persistida.
        return convertirEntidadADTO(resenaGuardada); // Convierte la entidad guardada en DTO y la devuelve.
    }

    // @Transactional porque modifica una reseña existente en la base de datos.
    @Transactional
    public ResenasDTO actualizar(Long id, ResenasDTO dto) { // Actualiza los datos de una reseña existente por su ID.
        Resenas resena = resenasRepository.findById(id) // Busca la reseña existente por su ID.
                .orElseThrow(() -> new RuntimeException("Reseña no encontrada con id: " + id)); // Si no existe, lanza una excepción.

        resena.setCalificacion(dto.getCalificacion()); // Actualiza la calificación con el valor recibido en el DTO.
        resena.setComentario(dto.getComentario()); // Actualiza el comentario con el valor recibido en el DTO.
        resena.setVerificada(dto.getVerificada()); // Actualiza si la reseña está verificada.

        Resenas resenaActualizada = resenasRepository.save(resena); // Persiste los cambios y devuelve la entidad actualizada.
        return convertirEntidadADTO(resenaActualizada); // Convierte la entidad actualizada en DTO y la devuelve.
    }

    // @Transactional porque elimina un registro de la base de datos.
    @Transactional
    public void eliminar(Long id) { // Elimina una reseña de la base de datos por su ID.
        if (!resenasRepository.existsById(id)) { // Verifica si la reseña existe antes de intentar borrarla.
            throw new RuntimeException("Reseña no encontrada con id: " + id); // Si no existe, lanza una excepción informativa.
        }
        resenasRepository.deleteById(id); // Borra el registro de la reseña con ese ID de la base de datos.
    }

    // @Transactional(readOnly = true) porque solo cuenta reseñas sin modificarlas.
    @Transactional(readOnly = true)
    public long contarPorProducto(Long productoId) { // Cuenta el total de reseñas de un producto para actualizar el contador total_resenas.
        return resenasRepository.countByProducto_Id(productoId); // Consulta al repositorio cuántas reseñas tiene ese producto.
    }

    // Método privado auxiliar que convierte una entidad Resenas en su DTO ResenasDTO.
    private ResenasDTO convertirEntidadADTO(Resenas resena) {
        ResenasDTO dto = new ResenasDTO(); // Crea una instancia vacía del DTO.
        dto.setId(resena.getId()); // Copia el ID de la entidad al DTO.
        dto.setProductoId(resena.getProducto().getId()); // Copia el ID del producto relacionado al DTO.
        if (resena.getUsuario() != null) { // Si el usuario relacionado existe, copia su ID al DTO.
            dto.setUsuarioId(resena.getUsuario().getId()); // Copia el ID del usuario al DTO.
        }
        dto.setNombre(resena.getNombre()); // Copia el nombre del autor al DTO.
        dto.setUbicacion(resena.getUbicacion()); // Copia la ubicación del autor al DTO.
        dto.setCalificacion(resena.getCalificacion()); // Copia la calificación de la reseña al DTO.
        dto.setComentario(resena.getComentario()); // Copia el comentario de la reseña al DTO.
        dto.setVerificada(resena.getVerificada()); // Copia si la reseña está verificada al DTO.
        dto.setCreadoEn(resena.getCreadoEn()); // Copia la fecha de creación al DTO.
        return dto; // Devuelve el DTO poblado.
    }
}
