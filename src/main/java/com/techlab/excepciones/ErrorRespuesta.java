package com.techlab.excepciones;

import java.time.LocalDateTime;

// Forma del JSON que devuelve la API cuando algo sale mal.
// El front muestra el campo "mensaje" al usuario.
// Un record es una clase que solo guarda datos: Java genera constructor y getters.
public record ErrorRespuesta(int codigo, String mensaje, LocalDateTime fecha) {

    public ErrorRespuesta(int codigo, String mensaje) {
        this(codigo, mensaje, LocalDateTime.now());
    }
}
