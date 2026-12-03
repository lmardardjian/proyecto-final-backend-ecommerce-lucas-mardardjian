package com.techlab.pedidos.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.techlab.pedidos.model.CambioEstadoRequest;
import com.techlab.pedidos.model.Pedido;
import com.techlab.pedidos.model.PedidoRequest;
import com.techlab.pedidos.service.PedidoService;

import jakarta.validation.Valid;

// Endpoints REST de pedidos. El historial por usuario está en UsuarioController
// (GET /api/usuarios/{id}/pedidos). Los errores los responde el ManejadorGlobalExcepciones.
@RestController
@RequestMapping("/api/pedidos")
public class PedidoController {

    private final PedidoService pedidoService;

    public PedidoController(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    // POST /api/pedidos  -> 201; 400 sin stock o con datos inválidos; 404 usuario o producto inexistente
    @PostMapping
    public ResponseEntity<Pedido> crear(@Valid @RequestBody PedidoRequest request) {
        Pedido creado = pedidoService.crear(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(creado);
    }

    // GET /api/pedidos  -> 200
    @GetMapping
    public ResponseEntity<List<Pedido>> listar() {
        return ResponseEntity.ok(pedidoService.listar());
    }

    // GET /api/pedidos/{id}  -> 200, o 404 si no existe
    @GetMapping("/{id}")
    public ResponseEntity<Pedido> buscarPorId(@PathVariable Integer id) {
        return ResponseEntity.ok(pedidoService.buscarPorId(id));
    }

    // PATCH /api/pedidos/{id}/estado con {"estado": "enviado"}  -> 200;
    // 400 si el estado no existe o el pedido ya está entregado o cancelado; 404 si no existe.
    // PATCH (y no PUT) porque se cambia una sola parte del pedido.
    @PatchMapping("/{id}/estado")
    public ResponseEntity<Pedido> cambiarEstado(@PathVariable Integer id,
            @Valid @RequestBody CambioEstadoRequest request) {
        return ResponseEntity.ok(pedidoService.cambiarEstado(id, request.estado()));
    }
}
