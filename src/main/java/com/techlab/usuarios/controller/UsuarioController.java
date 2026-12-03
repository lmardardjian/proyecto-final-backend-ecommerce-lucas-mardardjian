package com.techlab.usuarios.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.techlab.pedidos.model.Pedido;
import com.techlab.pedidos.service.PedidoService;
import com.techlab.usuarios.model.Usuario;
import com.techlab.usuarios.service.UsuarioService;

import jakarta.validation.Valid;

// Endpoints REST de usuarios. Los errores (404, 400) los responde el ManejadorGlobalExcepciones.
@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;
    private final PedidoService pedidoService;

    public UsuarioController(UsuarioService usuarioService, PedidoService pedidoService) {
        this.usuarioService = usuarioService;
        this.pedidoService = pedidoService;
    }

    // GET /api/usuarios/{id}/pedidos  -> 200 con el historial (del más nuevo al más viejo),
    // o 404 si el usuario no existe. Ruta pedida por la consigna.
    @GetMapping("/{id}/pedidos")
    public ResponseEntity<List<Pedido>> historialDePedidos(@PathVariable Integer id) {
        return ResponseEntity.ok(pedidoService.listarPorUsuario(id));
    }

    // GET /api/usuarios  -> 200
    @GetMapping
    public ResponseEntity<List<Usuario>> listar() {
        return ResponseEntity.ok(usuarioService.listar());
    }

    // GET /api/usuarios/{id}  -> 200, o 404 si no existe
    @GetMapping("/{id}")
    public ResponseEntity<Usuario> buscarPorId(@PathVariable Integer id) {
        return ResponseEntity.ok(usuarioService.buscarPorId(id));
    }

    // POST /api/usuarios  -> 201, o 400 si los datos son inválidos o el email ya existe
    @PostMapping
    public ResponseEntity<Usuario> crear(@Valid @RequestBody Usuario usuario) {
        Usuario creado = usuarioService.crear(usuario);
        return ResponseEntity.status(HttpStatus.CREATED).body(creado);
    }
}
