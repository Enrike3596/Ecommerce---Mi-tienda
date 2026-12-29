package com.tienda.tienda_online.Service; // Declara el paquete al que pertenece esta clase.

import com.tienda.tienda_online.Dtos.PagosDTO; // Importa el DTO que transporta los datos de pago entre cliente y backend.
import com.tienda.tienda_online.Entity.Pagos; // Importa la entidad JPA que representa la tabla "pagos".
import com.tienda.tienda_online.Entity.Pedidos; // Importa la entidad JPA de pedidos (relación uno a uno).
import com.tienda.tienda_online.Repository.PagosRepository; // Importa el repositorio de Spring Data JPA para pagos.
import com.tienda.tienda_online.Repository.PedidosRepository; // Repositorio para resolver la relación pedido.
import org.springframework.stereotype.Service; // Importa @Service para marcar esta clase como componente de lógica de negocio.
import org.springframework.transaction.annotation.Transactional; // Importa @Transactional para gestionar transacciones de base de datos.
import java.util.List; // Importa List para trabajar con colecciones.
import java.util.stream.Collectors; // Importa Collectors para transformar colecciones.

@Service // @Service indica a Spring que esta clase es un bean de servicio gestionado por el contenedor.
public class PagosService {

    private final PagosRepository pagosRepository; // Repositorio para acceder a los datos de pagos.
    private final PedidosRepository pedidosRepository; // Repositorio para obtener la entidad Pedidos al asignar la relación.

    // Constructor que recibe ambos repositorios; Spring los inyecta automáticamente al crear el servicio.
    public PagosService(PagosRepository pagosRepository, PedidosRepository pedidosRepository) {
        this.pagosRepository = pagosRepository; // Asigna el repositorio de pagos al atributo de la clase.
        this.pedidosRepository = pedidosRepository; // Asigna el repositorio de pedidos al atributo de la clase.
    }

    // @Transactional(readOnly = true) porque solo lee pagos sin modificarlos.
    @Transactional(readOnly = true)
    public List<PagosDTO> listarTodos() { // Devuelve una lista de DTOs con todos los pagos registrados.
        return pagosRepository.findAll() // Obtiene todas las entidades de pago de la base de datos.
                .stream() // Convierte la lista en un flujo para transformar cada elemento.
                .map(pago -> convertirEntidadADTO(pago)) // Transforma cada entidad en su DTO equivalente.
                .collect(Collectors.toList()); // Reúne los DTOs en una lista y la devuelve.
    }

    // @Transactional(readOnly = true) porque solo consulta un pago existente.
    @Transactional(readOnly = true)
    public PagosDTO buscarPorId(Long id) { // Busca un pago por su ID y devuelve su DTO.
        Pagos pago = pagosRepository.findById(id) // Intenta obtener el pago por su ID (devuelve Optional).
                .orElseThrow(() -> new RuntimeException("Pago no encontrado con id: " + id)); // Si no existe, lanza una excepción.
        return convertirEntidadADTO(pago); // Convierte la entidad en DTO y la devuelve.
    }

    // @Transactional(readOnly = true) porque solo busca el pago de un pedido sin modificarlo.
    @Transactional(readOnly = true)
    public PagosDTO buscarPorPedido(Long pedidoId) { // Obtiene el pago asociado a un pedido (relación uno a uno) para consultar su estado.
        Pagos pago = pagosRepository.findByPedido_Id(pedidoId) // Consulta al repositorio el pago de ese pedido.
                .orElseThrow(() -> new RuntimeException("Pago no encontrado para el pedido con id: " + pedidoId)); // Si no existe, lanza una excepción.
        return convertirEntidadADTO(pago); // Convierte la entidad en DTO y la devuelve.
    }

    // @Transactional(readOnly = true) porque solo verifica existencia sin escribir.
    @Transactional(readOnly = true)
    public boolean existePorPedido(Long pedidoId) { // Verifica si un pedido ya tiene un pago registrado para evitar duplicados.
        return pagosRepository.existsByPedido_Id(pedidoId); // Consulta si ya existe un pago para ese pedido.
    }

    // @Transactional(readOnly = true) porque solo lista pagos por estado sin modificarlos.
    @Transactional(readOnly = true)
    public List<PagosDTO> listarPorEstado(String estado) { // Lista los pagos en un estado concreto (PENDIENTE, APROBADO, RECHAZADO) del más reciente al más antiguo.
        return pagosRepository.findByEstadoOrderByCreadoEnDesc(estado) // Obtiene los pagos con ese estado ordenados por fecha descendente.
                .stream() // Convierte en flujo para transformar cada entidad.
                .map(pago -> convertirEntidadADTO(pago)) // Transforma cada entidad en su DTO.
                .collect(Collectors.toList()); // Reúne los DTOs en una lista y la devuelve.
    }

    // @Transactional porque crea un nuevo pago en la base de datos.
    @Transactional
    public PagosDTO crear(PagosDTO dto) { // Crea un nuevo pago a partir de los datos del DTO.
        if (existePorPedido(dto.getPedidoId())) { // Comprueba si el pedido ya tiene un pago registrado para evitar duplicados.
            throw new RuntimeException("El pedido ya tiene un pago registrado: " + dto.getPedidoId()); // Si existe, lanza una excepción informativa.
        }

        Pagos pago = new Pagos(); // Instancia una nueva entidad de pago vacía.

        // Resuelve la relación: busca el pedido padre por su ID y lo asigna al pago (uno a uno).
        Pedidos pedido = pedidosRepository.findById(dto.getPedidoId()) // Obtiene el pedido asociado por su ID.
                .orElseThrow(() -> new RuntimeException("Pedido no encontrado con id: " + dto.getPedidoId()));
        pago.setPedido(pedido); // Asigna la entidad Pedidos a la relación uno a uno del pago.

        pago.setReferenciaExterna(dto.getReferenciaExterna()); // Asigna la referencia del proveedor de pagos (opcional).
        pago.setMetodo(dto.getMetodo()); // Asigna el método de pago utilizado (tarjeta, transferencia, efectivo, etc.).
        pago.setMonto(dto.getMonto()); // Asigna el monto pagado en pesos colombianos.
        pago.setEstado(dto.getEstado()); // Asigna el estado del pago (PENDIENTE, APROBADO, RECHAZADO).

        Pagos pagoGuardado = pagosRepository.save(pago); // Guarda la entidad en la base de datos y devuelve la entidad persistida.
        return convertirEntidadADTO(pagoGuardado); // Convierte la entidad guardada en DTO y la devuelve.
    }

    // @Transactional porque modifica un pago existente en la base de datos.
    @Transactional
    public PagosDTO actualizar(Long id, PagosDTO dto) { // Actualiza los datos de un pago existente identificado por su ID.
        Pagos pago = pagosRepository.findById(id) // Busca el pago existente por su ID.
                .orElseThrow(() -> new RuntimeException("Pago no encontrado con id: " + id)); // Si no existe, lanza una excepción.

        pago.setEstado(dto.getEstado()); // Actualiza el estado del pago con el valor recibido en el DTO.
        pago.setMetodo(dto.getMetodo()); // Actualiza el método de pago.
        pago.setReferenciaExterna(dto.getReferenciaExterna()); // Actualiza la referencia externa de la transacción.

        Pagos pagoActualizado = pagosRepository.save(pago); // Persiste los cambios y devuelve la entidad actualizada.
        return convertirEntidadADTO(pagoActualizado); // Convierte la entidad actualizada en DTO y la devuelve.
    }

    // @Transactional porque elimina un registro de la base de datos.
    @Transactional
    public void eliminar(Long id) { // Elimina un pago de la base de datos por su ID.
        if (!pagosRepository.existsById(id)) { // Verifica si el pago existe antes de intentar borrarlo.
            throw new RuntimeException("Pago no encontrado con id: " + id); // Si no existe, lanza una excepción informativa.
        }
        pagosRepository.deleteById(id); // Borra el registro del pago con ese ID de la base de datos.
    }

    // Método privado auxiliar que convierte una entidad Pagos en su DTO PagosDTO.
    private PagosDTO convertirEntidadADTO(Pagos pago) {
        PagosDTO dto = new PagosDTO(); // Crea una instancia vacía del DTO.
        dto.setId(pago.getId()); // Copia el ID de la entidad al DTO.
        dto.setPedidoId(pago.getPedido().getId()); // Copia el ID del pedido relacionado al DTO.
        dto.setReferenciaExterna(pago.getReferenciaExterna()); // Copia la referencia externa al DTO.
        dto.setMetodo(pago.getMetodo()); // Copia el método de pago al DTO.
        dto.setMonto(pago.getMonto()); // Copia el monto pagado al DTO.
        dto.setEstado(pago.getEstado()); // Copia el estado del pago al DTO.
        dto.setCreadoEn(pago.getCreadoEn()); // Copia la fecha de creación al DTO.
        dto.setActualizadoEn(pago.getActualizadoEn()); // Copia la fecha de última actualización al DTO.
        return dto; // Devuelve el DTO poblado.
    }
}
