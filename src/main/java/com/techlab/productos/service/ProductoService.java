package com.techlab.productos.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.techlab.excepciones.ProductoNoEncontradoException;
import com.techlab.pedidos.repository.LineaPedidoRepository;
import com.techlab.productos.model.Producto;
import com.techlab.productos.repository.ProductoRepository;

// Lógica de productos: lo que en la preentrega hacía GestorProductos,
// pero guardando en MySQL a través del repository.
@Service
public class ProductoService {

    private final ProductoRepository productoRepository;
    private final CategoriaService categoriaService;
    private final LineaPedidoRepository lineaPedidoRepository;

    // Spring pasa las dependencias solo (inyección por constructor).
    public ProductoService(ProductoRepository productoRepository, CategoriaService categoriaService,
            LineaPedidoRepository lineaPedidoRepository) {
        this.productoRepository = productoRepository;
        this.categoriaService = categoriaService;
        this.lineaPedidoRepository = lineaPedidoRepository;
    }

    public List<Producto> listar() {
        return productoRepository.findAll();
    }

    public Producto buscarPorId(Integer id) {
        return productoRepository.findById(id)
                .orElseThrow(() -> new ProductoNoEncontradoException(
                        "No existe un producto con ID " + id + "."));
    }

    // Devuelve los productos cuyo nombre contiene el texto (lista vacía si no hay ninguno).
    public List<Producto> buscarPorNombre(String nombre) {
        return productoRepository.findByNombreContainingIgnoreCase(nombre.trim());
    }

    // El JSON trae "categoriaId": se busca esa categoría (404 si no existe) y se asigna.
    public Producto crear(Producto producto) {
        producto.setCategoria(categoriaService.buscarPorId(producto.getCategoriaId()));
        return productoRepository.save(producto);
    }

    // Se busca el producto que ya existe y se le cambian los datos con los setters,
    // así se aplican las validaciones y no se puede pisar el id.
    public Producto actualizar(Integer id, Producto datos) {
        Producto existente = buscarPorId(id);
        existente.setNombre(datos.getNombre());
        existente.setDescripcion(datos.getDescripcion());
        existente.setPrecio(datos.getPrecio());
        existente.setStock(datos.getStock());
        existente.setImagenUrl(datos.getImagenUrl());
        existente.setCategoria(categoriaService.buscarPorId(datos.getCategoriaId()));
        return productoRepository.save(existente);
    }

    public void eliminar(Integer id) {
        // Si no existe, buscarPorId lanza la excepción.
        Producto existente = buscarPorId(id);
        // Si figura en algún pedido no se borra: el historial perdería ese producto.
        if (lineaPedidoRepository.existsByProducto_Id(id)) {
            throw new IllegalArgumentException("No se puede eliminar \"" + existente.getNombre()
                    + "\" porque figura en pedidos. Podés dejarlo con stock 0.");
        }
        productoRepository.delete(existente);
    }
}
