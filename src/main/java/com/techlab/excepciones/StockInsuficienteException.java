package com.techlab.excepciones;

// Se lanza cuando un pedido pide más unidades de un producto que las que hay en stock.
// El manejador global la convierte en 400 Bad Request con el mensaje.
public class StockInsuficienteException extends RuntimeException {
    public StockInsuficienteException(String mensaje) {
        super(mensaje);
    }
}
