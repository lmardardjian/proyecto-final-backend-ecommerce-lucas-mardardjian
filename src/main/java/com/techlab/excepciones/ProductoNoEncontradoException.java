package com.techlab.excepciones;

// Se lanza cuando se pide un producto con un id que no existe.
// Hereda de RecursoNoEncontradoException, así el manejador global responde 404.
public class ProductoNoEncontradoException extends RecursoNoEncontradoException {
    public ProductoNoEncontradoException(String mensaje) {
        super(mensaje);
    }
}
