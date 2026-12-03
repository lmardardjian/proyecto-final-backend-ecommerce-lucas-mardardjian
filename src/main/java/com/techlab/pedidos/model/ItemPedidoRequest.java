package com.techlab.pedidos.model;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

// Un ítem del pedido que manda el front: qué producto y cuántas unidades.
public record ItemPedidoRequest(

        @NotNull(message = "Cada ítem del pedido tiene que indicar el producto.")
        Integer productoId,

        @NotNull(message = "Cada ítem del pedido tiene que indicar la cantidad.")
        @Positive(message = "La cantidad de cada producto debe ser mayor a 0.")
        Integer cantidad) {
}
