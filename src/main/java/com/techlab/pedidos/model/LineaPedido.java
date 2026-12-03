package com.techlab.pedidos.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.techlab.productos.model.Producto;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

// Una línea de un pedido: qué producto, cuántas unidades y a qué precio.
@Entity
public class LineaPedido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    // El pedido al que pertenece la línea (columna pedido_id).
    // @JsonIgnore: el pedido ya muestra sus líneas; si la línea mostrara su pedido,
    // el JSON entraría en un bucle pedido -> líneas -> pedido -> ...
    @ManyToOne(optional = false)
    @JoinColumn(name = "pedido_id", nullable = false)
    @JsonIgnore
    private Pedido pedido;

    @ManyToOne(optional = false)
    @JoinColumn(name = "producto_id", nullable = false)
    private Producto producto;

    @Column(nullable = false)
    private int cantidad;

    // Precio del producto en el momento de la compra. Se guarda aparte porque el
    // precio del producto puede cambiar después, y el historial tiene que mostrar
    // lo que realmente se pagó.
    @Column(nullable = false)
    private double precioUnitario;

    // Constructor vacío: lo necesita JPA.
    public LineaPedido() {
    }

    public LineaPedido(Producto producto, int cantidad, double precioUnitario) {
        this.producto = producto;
        this.cantidad = cantidad;
        this.precioUnitario = precioUnitario;
    }

    // Subtotal de la línea: precio por cantidad. Aparece en el JSON como "subtotal".
    public double getSubtotal() {
        return precioUnitario * cantidad;
    }

    public Integer getId() {
        return this.id;
    }

    public Pedido getPedido() {
        return this.pedido;
    }

    public Producto getProducto() {
        return this.producto;
    }

    public int getCantidad() {
        return this.cantidad;
    }

    public double getPrecioUnitario() {
        return this.precioUnitario;
    }

    // Lo usa Pedido.agregarLinea para enlazar la línea con su pedido.
    void setPedido(Pedido pedido) {
        this.pedido = pedido;
    }
}
