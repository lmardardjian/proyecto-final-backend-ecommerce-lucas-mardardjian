package com.techlab.productos.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

// Endpoint provisorio para comprobar que la API arranca y responde (T5).
// Borrar en T42.
@RestController
public class PruebaController {

    @GetMapping("/api/prueba")
    public String prueba() {
        return "API de Librería Constantinopla funcionando";
    }
}
