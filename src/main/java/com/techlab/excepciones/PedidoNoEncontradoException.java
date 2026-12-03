package com.techlab.excepciones;

// Se lanza cuando se pide un pedido con un id que no existe.
// Hereda de RecursoNoEncontradoException, así el manejador global responde 404.
public class PedidoNoEncontradoException extends RecursoNoEncontradoException {
    public PedidoNoEncontradoException(String mensaje) {
        super(mensaje);
    }
}
