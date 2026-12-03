package com.techlab.productos.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

// Entidad JPA: cada objeto Producto es una fila de la tabla "producto".
@Entity
public class Producto {

    // El id lo genera MySQL (AUTO_INCREMENT). Es int como pide la consigna,
    // pero se usa Integer (el int que acepta null) porque
    // un producto que todavía no se guardó no tiene id (null).
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    // Las anotaciones de validación las revisa @Valid en el controller.
    // Si alguna falla, el manejador global responde 400 con el "message".

    @NotBlank(message = "El nombre no puede estar vacío.")
    @Column(nullable = false)
    private String nombre;

    // Puede quedar vacía. 1000 caracteres para que entre una sinopsis.
    @Size(max = 1000, message = "La descripción no puede superar los 1000 caracteres.")
    @Column(length = 1000)
    private String descripcion;

    @Positive(message = "El precio debe ser mayor a 0.")
    @Column(nullable = false)
    private double precio;

    @PositiveOrZero(message = "El stock no puede ser menor a 0.")
    @Column(nullable = false)
    private int stock;

    private String imagenUrl;

    // Constructor vacío: lo necesitan JPA (al leer de la base) y Jackson (al leer JSON).
    public Producto() {
    }

    public Producto(String nombre, String descripcion, double precio, int stock, String imagenUrl) {
        setNombre(nombre);
        setDescripcion(descripcion);
        setPrecio(precio);
        setStock(stock);
        setImagenUrl(imagenUrl);
    }

    // Getters

    public Integer getId() {
        return this.id;
    }

    public String getNombre() {
        return this.nombre;
    }

    public String getDescripcion() {
        return this.descripcion;
    }

    public double getPrecio() {
        return this.precio;
    }

    public int getStock() {
        return this.stock;
    }

    public String getImagenUrl() {
        return this.imagenUrl;
    }

    // Setters
    // No validan: de eso se encarga @Valid con las anotaciones de arriba.
    // (Jackson llama a los setters antes de @Valid, así que si tiraran una
    // excepción el usuario recibiría un mensaje genérico en vez del nuestro.)

    public void setNombre(String n) {
        // Si viene vacío se guarda tal cual, para que @NotBlank lo rechace con su mensaje.
        if (n == null || n.isBlank()) {
            this.nombre = n;
        } else {
            this.nombre = formatearNombreProducto(n);
        }
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public void setPrecio(double p) {
        this.precio = p;
    }

    public void setStock(int s) {
        this.stock = s;
    }

    public void setImagenUrl(String imagenUrl) {
        this.imagenUrl = imagenUrl;
    }

    // Métodos

    public static String formatearNombreProducto(String nombre) {
        nombre = nombre.trim().toLowerCase();
        // Dividimos en palabras
        String[] palabras = nombre.split(" ");
        StringBuilder sb = new StringBuilder();

        for (int i = 0; i < palabras.length; i++) {

            if (!palabras[i].isEmpty()) {
                String primeraLetra = palabras[i].substring(0, 1).toUpperCase();
                String resto = palabras[i].substring(1);
                sb.append(primeraLetra).append(resto);

                if (i < palabras.length - 1) {
                    sb.append(" ");
                }
            }
        }
        return sb.toString();
    }

    // Sobrescribe el toString() heredado de Object para mostrar el producto de
    // forma legible.
    @Override
    public String toString() {
        return String.format("\"%s\" (ID %d, precio $%.2f, stock %d)", nombre, id, precio, stock);
    }

}
