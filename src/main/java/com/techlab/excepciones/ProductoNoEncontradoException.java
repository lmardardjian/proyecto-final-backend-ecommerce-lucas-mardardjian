package com.techlab.excepciones;

// Se lanza cuando se pide un producto con un id que no existe.
// Extiende RuntimeException para no tener que declararla con throws.
public class ProductoNoEncontradoException extends RuntimeException {
    public ProductoNoEncontradoException(String mensaje) {
        super(mensaje);
    }
}
