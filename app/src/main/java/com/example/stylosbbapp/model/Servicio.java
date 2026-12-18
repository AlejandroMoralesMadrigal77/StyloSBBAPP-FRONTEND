package com.example.stylosbbapp.model;

public class Servicio {
    private Long idServicio;
    private String nombre;
    private String descripcion;
    private double precio;
    private int duracionMinutos;

    public Servicio() {}

    // Constructor rápido para referenciar un servicio solo por su ID (al crear citas)
    public Servicio(Long idServicio) {
        this.idServicio = idServicio;
    }

    // Constructor para crear o editar servicios (Silvia)
    public Servicio(String nombre, String descripcion, double precio, int duracionMinutos) {
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.precio = precio;
        this.duracionMinutos = duracionMinutos;
    }

    public Long getIdServicio() { return idServicio; }
    public void setIdServicio(Long idServicio) { this.idServicio = idServicio; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public double getPrecio() { return precio; }
    public void setPrecio(double precio) { this.precio = precio; }

    public int getDuracionMinutos() { return duracionMinutos; }
    public void setDuracionMinutos(int duracionMinutos) { this.duracionMinutos = duracionMinutos; }
}