package com.techlab.pedidos.model;

import jakarta.validation.constraints.NotBlank;

// Lo que se manda en PATCH /api/pedidos/{id}/estado: { "estado": "enviado" }
public record CambioEstadoRequest(

        @NotBlank(message = "El estado es obligatorio.")
        String estado) {
}
