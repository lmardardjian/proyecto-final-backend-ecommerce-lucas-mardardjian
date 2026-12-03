package com.techlab.pedidos.model;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

// Lo que manda el front al hacer POST /api/pedidos (formato de la consigna):
// { "usuarioId": 1, "itemsPedido": [ { "productoId": 3, "cantidad": 2 } ] }
// No es una entidad: solo sirve para leer ese JSON y validarlo.
public record PedidoRequest(

        @NotNull(message = "El usuario es obligatorio.")
        Integer usuarioId,

        // @Valid hace que también se validen los ítems de la lista.
        @NotEmpty(message = "El pedido tiene que tener al menos un producto.")
        List<@Valid ItemPedidoRequest> itemsPedido) {
}
