package com.techlab.pedidos.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.techlab.pedidos.model.Pedido;

// Acceso a la tabla "pedido". Spring Data genera la implementación.
@Repository
public interface PedidoRepository extends JpaRepository<Pedido, Integer> {

    // Historial de un usuario, del más nuevo al más viejo.
    // usuario.id -> Usuario_Id; OrderByFechaDesc ordena por fecha descendente.
    List<Pedido> findByUsuario_IdOrderByFechaDesc(Integer usuarioId);
}
