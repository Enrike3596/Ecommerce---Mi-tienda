package com.tienda.tienda_online.Service; // Declara el paquete al que pertenece esta clase.

import com.tienda.tienda_online.Dtos.PedidosDTO; // Importa el DTO que transporta los datos de pedido entre cliente y backend.
import com.tienda.tienda_online.Entity.Pedidos; // Importa la entidad JPA que representa la tabla "pedidos".
import com.tienda.tienda_online.Entity.Usuarios; // Importa la entidad JPA de usuarios (relación muchos a uno).
import com.tienda.tienda_online.Repository.PedidosRepository; // Importa el repositorio de Spring Data JPA para pedidos.
import com.tienda.tienda_online.Repository.UsuariosRepository; // Repositorio para resolver la relación usuario.
import org.springframework.stereotype.Service; // Importa @Service para marcar esta clase como componente de lógica de negocio.
import org.springframework.transaction.annotation.Transactional; // Importa @Transactional para gestionar transacciones de base de datos.
import java.util.List; // Importa List para trabajar con colecciones.
import java.util.stream.Collectors; // Importa Collectors para transformar colecciones.

@Service // @Service indica a Spring que esta clase es un bean de servicio gestionado por el contenedor.
public class PedidosService {

    private final PedidosRepository pedidosRepository; // Repositorio para acceder a los datos de pedidos.
    private final UsuariosRepository usuariosRepository; // Repositorio para obtener la entidad Usuarios al asignar la relación.

    // Constructor que recibe ambos repositorios; Spring los inyecta automáticamente al crear el servicio.
    public PedidosService(PedidosRepository pedidosRepository, UsuariosRepository usuariosRepository) {
        this.pedidosRepository = pedidosRepository; // Asigna el repositorio de pedidos al atributo de la clase.
        this.usuariosRepository = usuariosRepository; // Asigna el repositorio de usuarios al atributo de la clase.
    }

    // @Transactional(readOnly = true) porque solo lee pedidos sin modificarlos.
    @Transactional(readOnly = true)
    public List<PedidosDTO> listarTodos() { // Devuelve una lista de DTOs con todos los pedidos registrados.
        return pedidosRepository.findAll() // Obtiene todas las entidades de pedido de la base de datos.
                .stream() // Convierte la lista en un flujo para transformar cada elemento.
                .map(pedido -> convertirEntidadADTO(pedido)) // Transforma cada entidad en su DTO equivalente.
                .collect(Collectors.toList()); // Reúne los DTOs en una lista y la devuelve.
    }

    // @Transactional(readOnly = true) porque solo consulta un pedido existente.
    @Transactional(readOnly = true)
    public PedidosDTO buscarPorId(Long id) { // Busca un pedido por su ID y devuelve su DTO.
        Pedidos pedido = pedidosRepository.findById(id) // Intenta obtener el pedido por su ID (devuelve Optional).
                .orElseThrow(() -> new RuntimeException("Pedido no encontrado con id: " + id)); // Si no existe, lanza una excepción.
        return convertirEntidadADTO(pedido); // Convierte la entidad en DTO y la devuelve.
    }

    // @Transactional(readOnly = true) porque solo busca un pedido por referencia sin modificarlo.
    @Transactional(readOnly = true)
    public PedidosDTO buscarPorReferencia(String referencia) { // Busca un pedido por su referencia única (por ejemplo, MAR-XXXXXX) para seguimiento.
        Pedidos pedido = pedidosRepository.findByReferencia(referencia) // Consulta al repositorio el pedido con esa referencia.
                .orElseThrow(() -> new RuntimeException("Pedido no encontrado con referencia: " + referencia)); // Si no existe, lanza una excepción.
        return convertirEntidadADTO(pedido); // Convierte la entidad en DTO y la devuelve.
    }

    // @Transactional(readOnly = true) porque solo verifica existencia sin escribir.
    @Transactional(readOnly = true)
    public boolean existePorReferencia(String referencia) { // Verifica si ya existe un pedido con esa referencia para evitar duplicados.
        return pedidosRepository.existsByReferencia(referencia); // Consulta si existe un pedido con esa referencia.
    }

    // @Transactional(readOnly = true) porque solo lista pedidos de un usuario sin modificarlos.
    @Transactional(readOnly = true)
    public List<PedidosDTO> listarPorUsuario(Long usuarioId) { // Lista el historial de pedidos de un usuario del más reciente al más antiguo.
        return pedidosRepository.findByUsuario_IdOrderByCreadoEnDesc(usuarioId) // Obtiene los pedidos del usuario ordenados por fecha de creación descendente.
                .stream() // Convierte en flujo para transformar cada entidad.
                .map(pedido -> convertirEntidadADTO(pedido)) // Transforma cada entidad en su DTO.
                .collect(Collectors.toList()); // Reúne los DTOs en una lista y la devuelve.
    }

    // @Transactional(readOnly = true) porque solo lista pedidos por estado sin modificarlos.
    @Transactional(readOnly = true)
    public List<PedidosDTO> listarPorEstado(String estado) { // Lista los pedidos en un estado concreto (PENDIENTE, APROBADO, etc.) del más reciente al más antiguo.
        return pedidosRepository.findByEstadoOrderByCreadoEnDesc(estado) // Obtiene los pedidos con ese estado ordenados por fecha descendente.
                .stream() // Convierte en flujo para transformar cada entidad.
                .map(pedido -> convertirEntidadADTO(pedido)) // Transforma cada entidad en su DTO.
                .collect(Collectors.toList()); // Reúne los DTOs en una lista y la devuelve.
    }

    // @Transactional porque crea un nuevo pedido en la base de datos.
    @Transactional
    public PedidosDTO crear(PedidosDTO dto) { // Crea un nuevo pedido a partir de los datos del DTO.
        if (existePorReferencia(dto.getReferencia())) { // Comprueba si la referencia del pedido ya está registrada para evitar duplicados.
            throw new RuntimeException("La referencia del pedido ya existe: " + dto.getReferencia()); // Si existe, lanza una excepción informativa.
        }

        Pedidos pedido = new Pedidos(); // Instancia una nueva entidad de pedido vacía.
        pedido.setReferencia(dto.getReferencia()); // Asigna la referencia única del pedido (por ejemplo "MAR-XXXXXX").

        // Resuelve la relación usuario: si se envió un ID de usuario, lo asigna al pedido (opcional para invitados).
        if (dto.getUsuarioId() != null) {
            Usuarios usuario = usuariosRepository.findById(dto.getUsuarioId()) // Obtiene el usuario asociado por su ID.
                    .orElseThrow(() -> new RuntimeException("Usuario no encontrado con id: " + dto.getUsuarioId()));
            pedido.setUsuario(usuario); // Asigna la entidad Usuarios a la relación del pedido.
        }

        pedido.setNombreCliente(dto.getNombreCliente()); // Asigna el nombre del cliente que recibe el pedido.
        pedido.setEmail(dto.getEmail()); // Asigna el correo electrónico de contacto del cliente.
        pedido.setTelefono(dto.getTelefono()); // Asigna el teléfono de contacto del cliente.
        pedido.setDireccion(dto.getDireccion()); // Asigna la dirección de entrega del pedido.
        pedido.setMetodoPago(dto.getMetodoPago()); // Asigna el método de pago utilizado (tarjeta, transferencia, etc.).
        pedido.setSubtotal(dto.getSubtotal()); // Asigna el subtotal del pedido en pesos colombianos.
        pedido.setDescuento(dto.getDescuento() != null ? dto.getDescuento() : 0L); // Asigna el descuento aplicado; si es null, usa 0.
        pedido.setEnvio(dto.getEnvio() != null ? dto.getEnvio() : 0L); // Asigna el costo de envío; si es null, usa 0.
        pedido.setTotal(dto.getTotal()); // Asigna el monto total del pedido.
        pedido.setEstado(dto.getEstado()); // Asigna el estado del pedido (PENDIENTE, APROBADO, ENVIADO, ENTREGADO, CANCELADO).

        Pedidos pedidoGuardado = pedidosRepository.save(pedido); // Guarda la entidad en la base de datos y devuelve la entidad persistida (con ID generado).
        return convertirEntidadADTO(pedidoGuardado); // Convierte la entidad guardada en DTO y la devuelve.
    }

    // @Transactional porque modifica un pedido existente en la base de datos.
    @Transactional
    public PedidosDTO actualizar(Long id, PedidosDTO dto) { // Actualiza los datos de un pedido existente identificado por su ID.
        Pedidos pedido = pedidosRepository.findById(id) // Busca el pedido existente por su ID.
                .orElseThrow(() -> new RuntimeException("Pedido no encontrado con id: " + id)); // Si no existe, lanza una excepción.

        pedido.setEstado(dto.getEstado()); // Actualiza el estado del pedido con el valor recibido en el DTO.
        pedido.setTotal(dto.getTotal()); // Actualiza el monto total del pedido.
        pedido.setDireccion(dto.getDireccion()); // Actualiza la dirección de entrega.
        pedido.setMetodoPago(dto.getMetodoPago()); // Actualiza el método de pago.

        Pedidos pedidoActualizado = pedidosRepository.save(pedido); // Persiste los cambios y devuelve la entidad actualizada.
        return convertirEntidadADTO(pedidoActualizado); // Convierte la entidad actualizada en DTO y la devuelve.
    }

    // @Transactional porque elimina un registro de la base de datos.
    @Transactional
    public void eliminar(Long id) { // Elimina un pedido de la base de datos por su ID.
        if (!pedidosRepository.existsById(id)) { // Verifica si el pedido existe antes de intentar borrarlo.
            throw new RuntimeException("Pedido no encontrado con id: " + id); // Si no existe, lanza una excepción informativa.
        }
        pedidosRepository.deleteById(id); // Borra el registro del pedido con ese ID de la base de datos.
    }

    // Método privado auxiliar que convierte una entidad Pedidos en su DTO PedidosDTO.
    private PedidosDTO convertirEntidadADTO(Pedidos pedido) {
        PedidosDTO dto = new PedidosDTO(); // Crea una instancia vacía del DTO.
        dto.setId(pedido.getId()); // Copia el ID de la entidad al DTO.
        dto.setReferencia(pedido.getReferencia()); // Copia la referencia del pedido al DTO.
        if (pedido.getUsuario() != null) { // Si el usuario relacionado existe, copia su ID al DTO.
            dto.setUsuarioId(pedido.getUsuario().getId()); // Copia el ID del usuario al DTO.
        }
        dto.setNombreCliente(pedido.getNombreCliente()); // Copia el nombre del cliente al DTO.
        dto.setEmail(pedido.getEmail()); // Copia el correo del cliente al DTO.
        dto.setTelefono(pedido.getTelefono()); // Copia el teléfono del cliente al DTO.
        dto.setDireccion(pedido.getDireccion()); // Copia la dirección de entrega al DTO.
        dto.setMetodoPago(pedido.getMetodoPago()); // Copia el método de pago al DTO.
        dto.setSubtotal(pedido.getSubtotal()); // Copia el subtotal del pedido al DTO.
        dto.setDescuento(pedido.getDescuento()); // Copia el descuento aplicado al DTO.
        dto.setEnvio(pedido.getEnvio()); // Copia el costo de envío al DTO.
        dto.setTotal(pedido.getTotal()); // Copia el monto total del pedido al DTO.
        dto.setEstado(pedido.getEstado()); // Copia el estado del pedido al DTO.
        dto.setCreadoEn(pedido.getCreadoEn()); // Copia la fecha de creación al DTO.
        return dto; // Devuelve el DTO poblado.
    }
}
