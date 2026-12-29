package com.tienda.tienda_online.Repository;

import com.tienda.tienda_online.Entity.Pedidos_Item;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface Pedidos_ItemRepository extends JpaRepository<Pedidos_Item, Long> {

    List<Pedidos_Item> findByPedido_Id(Long pedidoId); // Lista los ítems que componen un pedido para calcular totales y mostrar su detalle

    List<Pedidos_Item> findByProducto_Id(String productoId); // Lista los ítems vendidos de un producto para reportes o historial de ventas
}
