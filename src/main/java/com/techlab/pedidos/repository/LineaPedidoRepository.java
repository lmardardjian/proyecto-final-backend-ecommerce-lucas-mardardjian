package com.techlab.pedidos.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.techlab.pedidos.model.LineaPedido;

// Acceso a la tabla "linea_pedido". Las líneas se guardan junto con su pedido (cascade);
// este repositorio solo se usa para consultar.
@Repository
public interface LineaPedidoRepository extends JpaRepository<LineaPedido, Integer> {

    // ¿Este producto figura en algún pedido? Se usa antes de borrar un producto.
    boolean existsByProducto_Id(Integer productoId);
}
