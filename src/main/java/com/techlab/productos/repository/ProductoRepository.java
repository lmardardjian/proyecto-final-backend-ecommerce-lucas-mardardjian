package com.techlab.productos.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.techlab.productos.model.Producto;

// Acceso a la tabla "producto". Spring Data genera la implementación sola:
// findAll, findById, save, deleteById, existsById, etc.
// <Producto, Integer> = entidad que maneja y tipo de su id.
@Repository
public interface ProductoRepository extends JpaRepository<Producto, Integer> {

    // Spring arma la consulta a partir del nombre del método:
    // findBy + Nombre + Containing (contiene el texto) + IgnoreCase (sin importar mayúsculas).
    // Equivale a: SELECT * FROM producto WHERE LOWER(nombre) LIKE LOWER('%texto%')
    List<Producto> findByNombreContainingIgnoreCase(String nombre);

    // ¿Hay algún producto de esta categoría? Se usa antes de borrar una categoría.
    // El "_" le indica a Spring que recorra categoria.id (y no un campo "categoriaId").
    boolean existsByCategoria_Id(Integer categoriaId);
}
