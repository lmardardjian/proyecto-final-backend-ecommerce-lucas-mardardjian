package com.techlab.productos.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// Entidad JPA: cada categoría es una fila de la tabla "categoria".
// No guarda la lista de sus productos: la relación se define solo del lado de Producto
// (@ManyToOne). Así el JSON no entra en un bucle producto -> categoría -> productos -> ...
@Entity
public class Categoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @NotBlank(message = "El nombre de la categoría no puede estar vacío.")
    @Size(max = 100, message = "El nombre de la categoría no puede superar los 100 caracteres.")
    @Column(nullable = false, unique = true, length = 100)
    private String nombre;

    // Constructor vacío: lo necesitan JPA y Jackson.
    public Categoria() {
    }

    public Categoria(String nombre) {
        setNombre(nombre);
    }

    public Integer getId() {
        return this.id;
    }

    public String getNombre() {
        return this.nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = (nombre == null) ? null : nombre.trim();
    }

    @Override
    public String toString() {
        return String.format("\"%s\" (ID %d)", nombre, id);
    }
}
