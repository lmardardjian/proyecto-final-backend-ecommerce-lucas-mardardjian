package com.techlab.productos.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.techlab.productos.model.Categoria;

// Acceso a la tabla "categoria". Spring Data genera la implementación.
@Repository
public interface CategoriaRepository extends JpaRepository<Categoria, Integer> {

    // Para no repetir nombres: busca una categoría con ese nombre, sin importar mayúsculas.
    Optional<Categoria> findByNombreIgnoreCase(String nombre);
}
