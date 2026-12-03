package com.techlab.usuarios.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.techlab.usuarios.model.Usuario;

// Acceso a la tabla "usuario". Spring Data genera la implementación.
@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {

    // Para no repetir emails.
    boolean existsByEmail(String email);
}
