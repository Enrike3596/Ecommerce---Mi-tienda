package com.tienda.tienda_online.Repository;

import com.tienda.tienda_online.Entity.Pagos;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PagosRepository extends JpaRepository<Pagos, Long> {

    Optional<Pagos> findByPedido_Id(Long pedidoId); // Obtiene el pago asociado a un pedido (relación uno a uno) para consultar su estado

    boolean existsByPedido_Id(Long pedidoId); // Verifica si un pedido ya tiene un pago registrado para evitar duplicados

    List<Pagos> findByEstadoOrderByCreadoEnDesc(String estado); // Lista los pagos en un estado concreto (PENDIENTE, APROBADO, RECHAZADO) del más reciente al más antiguo
}
