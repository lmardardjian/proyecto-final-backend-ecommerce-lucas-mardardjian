package com.techlab.pedidos.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.techlab.usuarios.model.Usuario;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;

// Un pedido de un usuario, con sus líneas (producto + cantidad + precio).
@Entity
public class Pedido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    // Dueño del pedido (columna usuario_id).
    @ManyToOne(optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @Column(nullable = false)
    private LocalDateTime fecha;

    // STRING: en la tabla se guarda el nombre ("PENDIENTE") y no un número,
    // así agregar un estado nuevo no desordena los que ya existen.
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoPedido estado;

    @Column(nullable = false)
    private double total;

    // Un pedido tiene muchas líneas. mappedBy: la relación la guarda LineaPedido (pedido_id).
    // cascade ALL: al guardar el pedido se guardan sus líneas.
    // EAGER: las líneas se cargan junto con el pedido (el historial siempre las muestra).
    @OneToMany(mappedBy = "pedido", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<LineaPedido> lineas = new ArrayList<>();

    // Constructor vacío: lo necesita JPA.
    public Pedido() {
    }

    // Un pedido nuevo arranca con la fecha actual y en estado PENDIENTE.
    public Pedido(Usuario usuario) {
        this.usuario = usuario;
        this.fecha = LocalDateTime.now();
        this.estado = EstadoPedido.PENDIENTE;
    }

    // Agrega una línea y la enlaza con este pedido.
    public void agregarLinea(LineaPedido linea) {
        linea.setPedido(this);
        this.lineas.add(linea);
    }

    // Suma los subtotales (precio x cantidad) de todas las líneas.
    public double calcularTotal() {
        double suma = 0;
        for (LineaPedido linea : lineas) {
            suma += linea.getSubtotal();
        }
        return suma;
    }

    public Integer getId() {
        return this.id;
    }

    public Usuario getUsuario() {
        return this.usuario;
    }

    public LocalDateTime getFecha() {
        return this.fecha;
    }

    public EstadoPedido getEstado() {
        return this.estado;
    }

    public double getTotal() {
        return this.total;
    }

    public List<LineaPedido> getLineas() {
        return this.lineas;
    }

    public void setEstado(EstadoPedido estado) {
        this.estado = estado;
    }

    public void setTotal(double total) {
        this.total = total;
    }
}
