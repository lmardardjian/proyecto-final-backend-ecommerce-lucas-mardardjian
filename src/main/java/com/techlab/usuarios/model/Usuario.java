package com.techlab.usuarios.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// Usuario mínimo (sin login): alcanza para saber de quién es cada pedido
// y para el historial GET /api/usuarios/{id}/pedidos.
@Entity
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @NotBlank(message = "El nombre del usuario no puede estar vacío.")
    @Size(max = 100, message = "El nombre del usuario no puede superar los 100 caracteres.")
    @Column(nullable = false, length = 100)
    private String nombre;

    @NotBlank(message = "El email no puede estar vacío.")
    @Email(message = "El email no tiene un formato válido.")
    @Column(nullable = false, unique = true)
    private String email;

    // Constructor vacío: lo necesitan JPA y Jackson.
    public Usuario() {
    }

    public Usuario(String nombre, String email) {
        setNombre(nombre);
        setEmail(email);
    }

    public Integer getId() {
        return this.id;
    }

    public String getNombre() {
        return this.nombre;
    }

    public String getEmail() {
        return this.email;
    }

    public void setNombre(String nombre) {
        this.nombre = (nombre == null) ? null : nombre.trim();
    }

    // El email se guarda en minúsculas para que "Ana@Mail.com" y "ana@mail.com" sean el mismo.
    public void setEmail(String email) {
        this.email = (email == null) ? null : email.trim().toLowerCase();
    }

    @Override
    public String toString() {
        return String.format("%s <%s> (ID %d)", nombre, email, id);
    }
}
