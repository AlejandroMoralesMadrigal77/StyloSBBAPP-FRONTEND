package com.example.stylosbbapp.network;

import com.example.stylosbbapp.model.CitaDTO;
import com.example.stylosbbapp.model.CitaRequest;
import com.example.stylosbbapp.model.LoginRequest;
import com.example.stylosbbapp.model.Servicio;
import com.example.stylosbbapp.model.Usuario;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;

public interface StyloApiService {

    // Autenticación
    @POST("auth/registro")
    Call<Usuario> registrar(@Body Usuario usuario);

    @POST("auth/login")
    Call<Usuario> login(@Body LoginRequest loginRequest);

    // Servicios
    @GET("servicios")
    Call<List<Servicio>> obtenerServicios();

    @POST("servicios")
    Call<Servicio> crearServicio(@Body Servicio servicio);

    @PUT("servicios/{id}")
    Call<Servicio> actualizarServicio(@Path("id") Long id, @Body Servicio servicio);

    @DELETE("servicios/{id}")
    Call<Void> borrarServicio(@Path("id") Long id);

    // Citas
    @GET("citas")
    Call<List<CitaDTO>> obtenerTodasCitas();

    @GET("citas/fecha/{fecha}")
    Call<List<CitaDTO>> obtenerCitasPorFecha(@Path("fecha") String fecha);

    @GET("citas/usuario/{idUsuario}")
    Call<List<CitaDTO>> obtenerCitasPorUsuario(@Path("idUsuario") Long idUsuario);

    @POST("citas")
    Call<CitaDTO> crearCita(@Body CitaRequest citaRequest);

    @PUT("citas/{id}")
    Call<CitaDTO> actualizarCita(@Path("id") Long id, @Body CitaRequest citaRequest);

    @DELETE("citas/{id}")
    Call<Void> borrarCita(@Path("id") Long id);
}