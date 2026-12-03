package com.techlab.excepciones;

// Se lanza cuando se pide una categoría con un id que no existe.
// Hereda de RecursoNoEncontradoException, así el manejador global responde 404.
public class CategoriaNoEncontradaException extends RecursoNoEncontradoException {
    public CategoriaNoEncontradaException(String mensaje) {
        super(mensaje);
    }
}
