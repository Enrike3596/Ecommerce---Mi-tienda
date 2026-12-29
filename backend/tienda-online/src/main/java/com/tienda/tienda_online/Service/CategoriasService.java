package com.tienda.tienda_online.Service; // Declara el paquete al que pertenece esta clase.

import com.tienda.tienda_online.Dtos.CategoriasDTO; // Importa el DTO que transporta los datos de categoría entre cliente y backend.
import com.tienda.tienda_online.Entity.Categorias; // Importa la entidad JPA que representa la tabla "categorias".
import com.tienda.tienda_online.Repository.CategoriasRepository; // Importa el repositorio de Spring Data JPA para categorías.
import org.springframework.stereotype.Service; // Importa @Service para marcar esta clase como componente de lógica de negocio.
import org.springframework.transaction.annotation.Transactional; // Importa @Transactional para gestionar transacciones de base de datos.
import java.util.List; // Importa List para trabajar con colecciones.
import java.util.stream.Collectors; // Importa Collectors para transformar colecciones.

@Service // @Service indica a Spring que esta clase es un bean de servicio gestionado por el contenedor.
public class CategoriasService {

    private final CategoriasRepository categoriasRepository; // Atributo final con la referencia al repositorio de categorías.

    // Constructor que recibe el repositorio; Spring lo inyecta automáticamente al crear el servicio.
    public CategoriasService(CategoriasRepository categoriasRepository) {
        this.categoriasRepository = categoriasRepository; // Asigna el repositorio inyectado al atributo de la clase.
    }

    // @Transactional(readOnly = true) porque solo lee categorías sin modificarlas.
    @Transactional(readOnly = true)
    public List<CategoriasDTO> listarTodos() { // Devuelve una lista de DTOs con todas las categorías registradas.
        return categoriasRepository.findAll() // Obtiene todas las entidades de categoría de la base de datos.
                .stream() // Convierte la lista en un flujo para transformar cada elemento.
                .map(categoria -> convertirEntidadADTO(categoria)) // Transforma cada entidad en su DTO equivalente.
                .collect(Collectors.toList()); // Reúne los DTOs en una lista y la devuelve.
    }

    // @Transactional(readOnly = true) porque solo consulta una categoría existente.
    @Transactional(readOnly = true)
    public CategoriasDTO buscarPorId(String id) { // Busca una categoría por su ID (String) y devuelve su DTO.
        Categorias categoria = categoriasRepository.findById(id) // Intenta obtener la categoría por su ID (devuelve Optional).
                .orElseThrow(() -> new RuntimeException("Categoría no encontrada con id: " + id)); // Si no existe, lanza una excepción.
        return convertirEntidadADTO(categoria); // Convierte la entidad en DTO y la devuelve.
    }

    // @Transactional(readOnly = true) porque solo verifica existencia sin escribir.
    @Transactional(readOnly = true)
    public boolean existePorSlug(String slug) { // Verifica si ya existe una categoría con ese slug (URL amigable).
        return categoriasRepository.existsBySlug(slug); // Consulta si existe una categoría con ese slug.
    }

    // @Transactional(readOnly = true) porque solo busca una categoría por slug sin modificarla.
    @Transactional(readOnly = true)
    public CategoriasDTO buscarPorSlug(String slug) { // Busca una categoría por su slug único usado en URLs amigables.
        Categorias categoria = categoriasRepository.findBySlug(slug) // Consulta al repositorio la categoría con ese slug.
                .orElseThrow(() -> new RuntimeException("Categoría no encontrada con slug: " + slug)); // Si no existe, lanza excepción.
        return convertirEntidadADTO(categoria); // Convierte la entidad en DTO y la devuelve.
    }

    // @Transactional porque crea una nueva categoría en la base de datos.
    @Transactional
    public CategoriasDTO crear(CategoriasDTO dto) { // Crea una nueva categoría a partir de los datos del DTO.
        if (existePorSlug(dto.getSlug())) { // Comprueba si el slug ya está registrado para evitar duplicados.
            throw new RuntimeException("El slug ya existe: " + dto.getSlug()); // Si existe, lanza una excepción informativa.
        }

        Categorias categoria = new Categorias(); // Instancia una nueva entidad de categoría vacía.
        categoria.setId(dto.getId()); // Asigna el ID de la categoría (código único, por ejemplo "mujer").
        categoria.setNombre(dto.getNombre()); // Asigna el nombre visible de la categoría.
        categoria.setSlug(dto.getSlug()); // Asigna el slug para URLs amigables.
        categoria.setActiva(dto.getActiva() != null ? dto.getActiva() : true); // Asigna si está activa; si es null, usa true por defecto.

        Categorias categoriaGuardada = categoriasRepository.save(categoria); // Guarda la entidad en la base de datos y devuelve la entidad persistida.
        return convertirEntidadADTO(categoriaGuardada); // Convierte la entidad guardada en DTO y la devuelve.
    }

    // @Transactional porque modifica una categoría existente en la base de datos.
    @Transactional
    public CategoriasDTO actualizar(String id, CategoriasDTO dto) { // Actualiza los datos de una categoría existente identificada por su ID.
        Categorias categoria = categoriasRepository.findById(id) // Busca la categoría existente por su ID.
                .orElseThrow(() -> new RuntimeException("Categoría no encontrada con id: " + id)); // Si no existe, lanza una excepción.

        categoria.setNombre(dto.getNombre()); // Actualiza el nombre con el valor recibido en el DTO.
        categoria.setSlug(dto.getSlug()); // Actualiza el slug con el valor recibido en el DTO.
        categoria.setActiva(dto.getActiva()); // Actualiza si la categoría está activa o inactiva.

        Categorias categoriaActualizada = categoriasRepository.save(categoria); // Persiste los cambios y devuelve la entidad actualizada.
        return convertirEntidadADTO(categoriaActualizada); // Convierte la entidad actualizada en DTO y la devuelve.
    }

    // @Transactional porque elimina un registro de la base de datos.
    @Transactional
    public void eliminar(String id) { // Elimina una categoría de la base de datos por su ID.
        if (!categoriasRepository.existsById(id)) { // Verifica si la categoría existe antes de intentar borrarla.
            throw new RuntimeException("Categoría no encontrada con id: " + id); // Si no existe, lanza una excepción informativa.
        }
        categoriasRepository.deleteById(id); // Borra el registro de la categoría con ese ID de la base de datos.
    }

    // @Transactional(readOnly = true) porque solo lista categorías activas sin modificarlas.
    @Transactional(readOnly = true)
    public List<CategoriasDTO> listarActivas() { // Lista solo las categorías activas ordenadas alfabéticamente para el catálogo.
        return categoriasRepository.findByActivaTrueOrderByNombreAsc() // Obtiene categorías activas ordenadas por nombre.
                .stream() // Convierte en flujo para transformar cada entidad.
                .map(categoria -> convertirEntidadADTO(categoria)) // Transforma cada entidad en su DTO.
                .collect(Collectors.toList()); // Reúne los DTOs en una lista y la devuelve.
    }

    // Método privado auxiliar que convierte una entidad Categorias en su DTO CategoriasDTO.
    private CategoriasDTO convertirEntidadADTO(Categorias categoria) {
        CategoriasDTO dto = new CategoriasDTO(); // Crea una instancia vacía del DTO.
        dto.setId(categoria.getId()); // Copia el ID de la entidad al DTO.
        dto.setNombre(categoria.getNombre()); // Copia el nombre de la entidad al DTO.
        dto.setSlug(categoria.getSlug()); // Copia el slug de la entidad al DTO.
        dto.setActiva(categoria.getActiva()); // Copia si la categoría está activa al DTO.
        dto.setCreadoEn(categoria.getCreadoEn()); // Copia la fecha de creación al DTO.
        dto.setActualizadoEn(categoria.getActualizadoEn()); // Copia la fecha de última actualización al DTO.
        return dto; // Devuelve el DTO poblado.
    }
}
