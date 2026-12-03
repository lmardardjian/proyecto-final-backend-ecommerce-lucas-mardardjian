package com.techlab.excepciones;

// Se lanza cuando se pide un usuario con un id que no existe.
// Hereda de RecursoNoEncontradoException, así el manejador global responde 404.
public class UsuarioNoEncontradoException extends RecursoNoEncontradoException {
    public UsuarioNoEncontradoException(String mensaje) {
        super(mensaje);
    }
}
