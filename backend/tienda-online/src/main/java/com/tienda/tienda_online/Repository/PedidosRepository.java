package com.tienda.tienda_online.Repository;

import com.tienda.tienda_online.Entity.Pedidos;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PedidosRepository extends JpaRepository<Pedidos, Long> {

    Optional<Pedidos> findByReferencia(String referencia); // Busca un pedido por su referencia única (por ejemplo, MAR-XXXXXX) para seguimiento

    boolean existsByReferencia(String referencia); // Verifica si una referencia de pedido ya existe antes de generarla o guardarla

    List<Pedidos> findByUsuario_IdOrderByCreadoEnDesc(Long usuarioId); // Lista el historial de pedidos de un usuario del más reciente al más antiguo

    List<Pedidos> findByEstadoOrderByCreadoEnDesc(String estado); // Lista los pedidos en un estado concreto (PENDIENTE, APROBADO, etc.) del más reciente al más antiguo
}
