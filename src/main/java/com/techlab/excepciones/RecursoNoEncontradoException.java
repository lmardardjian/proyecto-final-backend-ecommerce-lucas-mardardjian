package com.techlab.excepciones;

// Excepción base para "no existe lo que se pidió" (producto, categoría, usuario, pedido...).
// Las excepciones concretas heredan de esta, así el manejador global responde 404
// a todas con un solo método.
public class RecursoNoEncontradoException extends RuntimeException {
    public RecursoNoEncontradoException(String mensaje) {
        super(mensaje);
    }
}
