package com.techlab.productos.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.techlab.excepciones.CategoriaNoEncontradaException;
import com.techlab.productos.model.Categoria;
import com.techlab.productos.repository.CategoriaRepository;
import com.techlab.productos.repository.ProductoRepository;

// Lógica de categorías (opción 2 del menú: Gestionar Categorías).
@Service
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;
    private final ProductoRepository productoRepository;

    public CategoriaService(CategoriaRepository categoriaRepository, ProductoRepository productoRepository) {
        this.categoriaRepository = categoriaRepository;
        this.productoRepository = productoRepository;
    }

    public List<Categoria> listar() {
        return categoriaRepository.findAll();
    }

    public Categoria buscarPorId(Integer id) {
        return categoriaRepository.findById(id)
                .orElseThrow(() -> new CategoriaNoEncontradaException(
                        "No existe una categoría con ID " + id + "."));
    }

    public Categoria crear(Categoria categoria) {
        validarNombreLibre(categoria.getNombre(), null);
        return categoriaRepository.save(categoria);
    }

    public Categoria actualizar(Integer id, Categoria datos) {
        Categoria existente = buscarPorId(id);
        validarNombreLibre(datos.getNombre(), id);
        existente.setNombre(datos.getNombre());
        return categoriaRepository.save(existente);
    }

    // No se puede borrar una categoría que todavía tiene productos:
    // esos productos quedarían sin categoría.
    public void eliminar(Integer id) {
        Categoria existente = buscarPorId(id);
        if (productoRepository.existsByCategoria_Id(id)) {
            throw new IllegalArgumentException("No se puede eliminar la categoría \""
                    + existente.getNombre() + "\" porque tiene productos asociados.");
        }
        categoriaRepository.delete(existente);
    }

    // Lanza 400 si ya hay otra categoría con ese nombre.
    // idActual es el de la categoría que se está editando (null al crear).
    private void validarNombreLibre(String nombre, Integer idActual) {
        Optional<Categoria> conEseNombre = categoriaRepository.findByNombreIgnoreCase(nombre.trim());
        if (conEseNombre.isPresent() && !conEseNombre.get().getId().equals(idActual)) {
            throw new IllegalArgumentException("Ya existe una categoría llamada \"" + nombre.trim() + "\".");
        }
    }
}
