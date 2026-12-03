package com.techlab.usuarios.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.techlab.excepciones.UsuarioNoEncontradoException;
import com.techlab.usuarios.model.Usuario;
import com.techlab.usuarios.repository.UsuarioRepository;

// Lógica de usuarios (mínima: listar, buscar y dar de alta).
@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;

    public UsuarioService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    public List<Usuario> listar() {
        return usuarioRepository.findAll();
    }

    public Usuario buscarPorId(Integer id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new UsuarioNoEncontradoException(
                        "No existe un usuario con ID " + id + "."));
    }

    public Usuario crear(Usuario usuario) {
        if (usuarioRepository.existsByEmail(usuario.getEmail())) {
            throw new IllegalArgumentException("Ya existe un usuario con el email " + usuario.getEmail() + ".");
        }
        return usuarioRepository.save(usuario);
    }
}
