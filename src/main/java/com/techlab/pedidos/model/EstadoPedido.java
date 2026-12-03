package com.techlab.pedidos.model;

// Estados posibles de un pedido. Al ser un enum, no se puede guardar un estado inventado.
// Un pedido nace PENDIENTE; ENTREGADO y CANCELADO son estados finales.
public enum EstadoPedido {
    PENDIENTE,
    CONFIRMADO,
    ENVIADO,
    ENTREGADO,
    CANCELADO;

    // ¿Se puede seguir cambiando el estado desde acá?
    public boolean esFinal() {
        return this == ENTREGADO || this == CANCELADO;
    }
}
