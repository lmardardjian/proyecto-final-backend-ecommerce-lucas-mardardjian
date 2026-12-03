package com.techlab.productos.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PostLoad;
import jakarta.persistence.Transient;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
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

    // Relación: muchos productos pertenecen a una categoría.
    // En la tabla "producto" se guarda como la columna categoria_id (clave foránea).
    // READ_ONLY: aparece en el JSON de respuesta como {"id": 1, "nombre": "..."},
    // pero se ignora si viene en el JSON de entrada (para eso está categoriaId).
    @ManyToOne(optional = false)
    @JoinColumn(name = "categoria_id", nullable = false)
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Categoria categoria;

    // Lo que manda el cliente al crear o editar: "categoriaId": 3 (como en la consigna).
    // @Transient: no es una columna, solo se usa para buscar la categoría.
    // WRITE_ONLY: se lee del JSON de entrada pero no se muestra en las respuestas.
    @Transient
    @NotNull(message = "La categoría es obligatoria.")
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private Integer categoriaId;

    // Constructor vacío: lo necesitan JPA (al leer de la base) y Jackson (al leer JSON).
    public Producto() {
    }

    public Producto(String nombre, String descripcion, double precio, int stock, String imagenUrl,
            Categoria categoria) {
        setNombre(nombre);
        setDescripcion(descripcion);
        setPrecio(precio);
        setStock(stock);
        setImagenUrl(imagenUrl);
        setCategoria(categoria);
    }

    // Al leer un producto de la base, categoriaId (que no es columna) queda en null.
    // Se completa con el id de su categoría para que la validación @NotNull
    // no falle cuando JPA vuelve a validar el producto al actualizarlo.
    @PostLoad
    private void completarCategoriaId() {
        if (categoria != null) {
            this.categoriaId = categoria.getId();
        }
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

    public Categoria getCategoria() {
        return this.categoria;
    }

    public Integer getCategoriaId() {
        return this.categoriaId;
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

    // Asigna la categoría y mantiene categoriaId en sincronía.
    public void setCategoria(Categoria categoria) {
        this.categoria = categoria;
        this.categoriaId = (categoria == null) ? null : categoria.getId();
    }

    public void setCategoriaId(Integer categoriaId) {
        this.categoriaId = categoriaId;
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
