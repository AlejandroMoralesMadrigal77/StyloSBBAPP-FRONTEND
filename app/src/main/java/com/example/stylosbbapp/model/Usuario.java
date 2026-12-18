package com.example.stylosbbapp.model;

public class Usuario {
    private Long idUsuario;
    private String nombre;
    private String email;
    private String telefono;
    private String contrasena;
    private String rol;

    public Usuario() {}

    // Constructor rápido para referenciar un usuario solo por su ID (al crear citas)
    public Usuario(Long idUsuario) {
        this.idUsuario = idUsuario;
    }

    // Constructor para el Registro
    public Usuario(String nombre, String email, String telefono, String contrasena) {
        this.nombre = nombre;
        this.email = email;
        this.telefono = telefono;
        this.contrasena = contrasena;
    }

    public Long getIdUsuario() { return idUsuario; }
    public void setIdUsuario(Long idUsuario) { this.idUsuario = idUsuario; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }

    public String getContrasena() { return contrasena; }
    public void setContrasena(String contrasena) { this.contrasena = contrasena; }

    public String getRol() { return rol; }
    public void setRol(String rol) { this.rol = rol; }
}