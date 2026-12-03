package com.techlab.pedidos.service;

import java.util.Arrays;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.techlab.excepciones.PedidoNoEncontradoException;
import com.techlab.excepciones.StockInsuficienteException;
import com.techlab.pedidos.model.EstadoPedido;
import com.techlab.pedidos.model.ItemPedidoRequest;
import com.techlab.pedidos.model.LineaPedido;
import com.techlab.pedidos.model.Pedido;
import com.techlab.pedidos.model.PedidoRequest;
import com.techlab.pedidos.repository.PedidoRepository;
import com.techlab.productos.model.Producto;
import com.techlab.productos.service.ProductoService;
import com.techlab.usuarios.model.Usuario;
import com.techlab.usuarios.service.UsuarioService;

// Lógica de pedidos: alta con validación y descuento de stock, consultas y cambios de estado.
@Service
public class PedidoService {

    private final PedidoRepository pedidoRepository;
    private final UsuarioService usuarioService;
    private final ProductoService productoService;

    public PedidoService(PedidoRepository pedidoRepository, UsuarioService usuarioService,
            ProductoService productoService) {
        this.pedidoRepository = pedidoRepository;
        this.usuarioService = usuarioService;
        this.productoService = productoService;
    }

    // Crea un pedido nuevo en estado PENDIENTE.
    // @Transactional: todo el método es una sola operación en la base. Si en algún
    // punto se lanza una excepción (por ejemplo, la tercera línea no tiene stock),
    // se deshace todo: no queda el pedido guardado ni se descuenta stock de las
    // líneas anteriores.
    @Transactional
    public Pedido crear(PedidoRequest request) {
        Usuario usuario = usuarioService.buscarPorId(request.usuarioId());
        Pedido pedido = new Pedido(usuario);

        for (ItemPedidoRequest item : request.itemsPedido()) {
            Producto producto = productoService.buscarPorId(item.productoId());
            int cantidad = item.cantidad();

            if (cantidad > producto.getStock()) {
                throw new StockInsuficienteException("Stock insuficiente para \"" + producto.getNombre()
                        + "\": pediste " + cantidad + " y hay " + producto.getStock() + ".");
            }

            // Se descuenta el stock y se guarda el precio actual en la línea.
            producto.setStock(producto.getStock() - cantidad);
            pedido.agregarLinea(new LineaPedido(producto, cantidad, producto.getPrecio()));
        }

        pedido.setTotal(pedido.calcularTotal());
        return pedidoRepository.save(pedido);
    }

    public List<Pedido> listar() {
        return pedidoRepository.findAll();
    }

    public Pedido buscarPorId(Integer id) {
        return pedidoRepository.findById(id)
                .orElseThrow(() -> new PedidoNoEncontradoException(
                        "No existe un pedido con ID " + id + "."));
    }

    // Historial de pedidos de un usuario (404 si el usuario no existe).
    public List<Pedido> listarPorUsuario(Integer usuarioId) {
        usuarioService.buscarPorId(usuarioId);
        return pedidoRepository.findByUsuario_IdOrderByFechaDesc(usuarioId);
    }

    // Cambia el estado de un pedido. Entregado y cancelado son finales.
    // Si se cancela, se devuelve el stock de cada línea.
    @Transactional
    public Pedido cambiarEstado(Integer id, String textoEstado) {
        EstadoPedido nuevoEstado = convertirEstado(textoEstado);
        Pedido pedido = buscarPorId(id);

        if (pedido.getEstado().esFinal()) {
            throw new IllegalArgumentException("El pedido #" + id + " ya está "
                    + pedido.getEstado().name().toLowerCase() + " y no se puede cambiar su estado.");
        }

        if (nuevoEstado == EstadoPedido.CANCELADO) {
            for (LineaPedido linea : pedido.getLineas()) {
                Producto producto = linea.getProducto();
                producto.setStock(producto.getStock() + linea.getCantidad());
            }
        }

        pedido.setEstado(nuevoEstado);
        return pedidoRepository.save(pedido);
    }

    // Convierte el texto que manda el cliente ("enviado") en el enum (ENVIADO).
    // valueOf lanza IllegalArgumentException si el texto no es ningún estado:
    // se atrapa con try/catch para responder con un mensaje que liste los válidos.
    private EstadoPedido convertirEstado(String texto) {
        try {
            return EstadoPedido.valueOf(texto.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            String validos = Arrays.toString(EstadoPedido.values()).toLowerCase();
            throw new IllegalArgumentException("El estado \"" + texto + "\" no existe. Estados válidos: " + validos + ".");
        }
    }
}
