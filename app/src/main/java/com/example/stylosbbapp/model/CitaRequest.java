package com.example.stylosbbapp.model;

public class CitaRequest {
    private String fecha;
    private String hora;
    private String estado;
    private Usuario usuario;
    private Servicio servicio;

    // Para reservar una cita nueva
    public CitaRequest(String fecha, String hora, Long idUsuario, Long idServicio) {
        this.fecha = fecha;
        this.hora = hora;
        this.usuario = new Usuario(idUsuario);
        this.servicio = new Servicio(idServicio);
    }

    // Para actualizar estado/fecha/hora de una cita existente
    public CitaRequest(String fecha, String hora, String estado, Long idUsuario, Long idServicio) {
        this.fecha = fecha;
        this.hora = hora;
        this.estado = estado;
        this.usuario = new Usuario(idUsuario);
        this.servicio = new Servicio(idServicio);
    }

    public String getFecha() { return fecha; }
    public String getHora() { return hora; }
    public String getEstado() { return estado; }
    public Usuario getUsuario() { return usuario; }
    public Servicio getServicio() { return servicio; }
}