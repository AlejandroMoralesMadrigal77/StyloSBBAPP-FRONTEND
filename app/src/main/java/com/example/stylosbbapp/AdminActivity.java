package com.example.stylosbbapp;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.stylosbbapp.adapter.CitaAdminAdapter;
import com.example.stylosbbapp.adapter.ServicioAdminAdapter;
import com.example.stylosbbapp.model.CitaDTO;
import com.example.stylosbbapp.model.CitaRequest;
import com.example.stylosbbapp.model.Servicio;
import com.example.stylosbbapp.network.RetrofitClient;
import com.example.stylosbbapp.util.SessionManager;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.io.IOException;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AdminActivity extends AppCompatActivity {

    private static final int COLOR_TAB_ACTIVA_BG = Color.parseColor("#8F6A16");
    private static final int COLOR_TAB_INACTIVA_BG = Color.parseColor("#F8F7F4");
    private static final int COLOR_TAB_ACTIVA_TXT = Color.WHITE;
    private static final int COLOR_TAB_INACTIVA_TXT = Color.parseColor("#8F6A16");

    private static final String[] ESTADOS_DISPONIBLES = {
            "PENDIENTE", "CONFIRMADA", "COMPLETADA", "CANCELADA"
    };

    private boolean mostrandoCitas = true;

    private SessionManager sessionManager;
    private MaterialButton btnTabCitas, btnTabServicios, btnNuevoServicio;
    private ProgressBar progressBar;
    private TextView tvMensaje;
    private RecyclerView rvAdmin;

    private CitaAdminAdapter citaAdminAdapter;
    private ServicioAdminAdapter servicioAdminAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_admin);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        sessionManager = new SessionManager(this);

        TextView tvSaludo = findViewById(R.id.tvSaludoAdmin);
        Button btnSalir = findViewById(R.id.btnSalirAdmin);
        btnTabCitas = findViewById(R.id.btnTabCitas);
        btnTabServicios = findViewById(R.id.btnTabServicios);
        btnNuevoServicio = findViewById(R.id.btnNuevoServicio);
        progressBar = findViewById(R.id.progressBarAdmin);
        tvMensaje = findViewById(R.id.tvMensajeAdmin);
        rvAdmin = findViewById(R.id.rvAdmin);

        String nombre = sessionManager.getNombre();
        tvSaludo.setText(!nombre.isEmpty() ? "Hola, " + nombre : "Panel de administración");

        rvAdmin.setLayoutManager(new LinearLayoutManager(this));

        citaAdminAdapter = new CitaAdminAdapter(new CitaAdminAdapter.OnAdminCitaActionListener() {
            @Override
            public void onCambiarEstadoClick(CitaDTO cita) {
                mostrarDialogoEstado(cita);
            }

            @Override
            public void onEliminarCitaClick(CitaDTO cita) {
                confirmarEliminarCita(cita);
            }
        });

        servicioAdminAdapter = new ServicioAdminAdapter(new ServicioAdminAdapter.OnAdminServicioActionListener() {
            @Override
            public void onEditarServicioClick(Servicio servicio) {
                mostrarDialogoServicio(servicio);
            }

            @Override
            public void onBorrarServicioClick(Servicio servicio) {
                confirmarBorrarServicio(servicio);
            }
        });

        btnTabCitas.setOnClickListener(v -> activarPestanaCitas());
        btnTabServicios.setOnClickListener(v -> activarPestanaServicios());
        btnNuevoServicio.setOnClickListener(v -> mostrarDialogoServicio(null));

        btnSalir.setOnClickListener(v -> {
            sessionManager.cerrarSesion();
            Intent intent = new Intent(AdminActivity.this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });

        activarPestanaCitas();
    }

    private void activarPestanaCitas() {
        mostrandoCitas = true;
        btnTabCitas.setBackgroundTintList(ColorStateList.valueOf(COLOR_TAB_ACTIVA_BG));
        btnTabCitas.setTextColor(COLOR_TAB_ACTIVA_TXT);
        btnTabServicios.setBackgroundTintList(ColorStateList.valueOf(COLOR_TAB_INACTIVA_BG));
        btnTabServicios.setTextColor(COLOR_TAB_INACTIVA_TXT);
        btnNuevoServicio.setVisibility(View.GONE);
        rvAdmin.setAdapter(citaAdminAdapter);
        cargarTodasCitas();
    }

    private void activarPestanaServicios() {
        mostrandoCitas = false;
        btnTabServicios.setBackgroundTintList(ColorStateList.valueOf(COLOR_TAB_ACTIVA_BG));
        btnTabServicios.setTextColor(COLOR_TAB_ACTIVA_TXT);
        btnTabCitas.setBackgroundTintList(ColorStateList.valueOf(COLOR_TAB_INACTIVA_BG));
        btnTabCitas.setTextColor(COLOR_TAB_INACTIVA_TXT);
        btnNuevoServicio.setVisibility(View.VISIBLE);
        rvAdmin.setAdapter(servicioAdminAdapter);
        cargarServicios();
    }

    // ---------- GESTIÓN DE CITAS ----------

    private void cargarTodasCitas() {
        progressBar.setVisibility(View.VISIBLE);
        tvMensaje.setVisibility(View.GONE);

        RetrofitClient.getApiService().obtenerTodasCitas().enqueue(new Callback<List<CitaDTO>>() {
            @Override
            public void onResponse(Call<List<CitaDTO>> call, Response<List<CitaDTO>> response) {
                if (!mostrandoCitas) return;
                progressBar.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null) {
                    List<CitaDTO> citas = response.body();
                    citaAdminAdapter.setCitas(citas);
                    if (citas.isEmpty()) {
                        tvMensaje.setText("No hay citas registradas.");
                        tvMensaje.setVisibility(View.VISIBLE);
                    }
                } else {
                    tvMensaje.setText(leerError(response, "No se pudieron cargar las citas."));
                    tvMensaje.setVisibility(View.VISIBLE);
                }
            }

            @Override
            public void onFailure(Call<List<CitaDTO>> call, Throwable t) {
                if (!mostrandoCitas) return;
                progressBar.setVisibility(View.GONE);
                tvMensaje.setText("Error de conexión con el servidor.\n(" + t.getClass().getSimpleName() + ")");
                tvMensaje.setVisibility(View.VISIBLE);
            }
        });
    }

    private void mostrarDialogoEstado(CitaDTO cita) {
        if (cita.getIdCita() == null || cita.getIdUsuario() == null || cita.getIdServicio() == null) {
            Toast.makeText(this, "Faltan datos en esta cita para poder actualizarla.", Toast.LENGTH_SHORT).show();
            return;
        }

        new AlertDialog.Builder(this)
                .setTitle("Cambiar estado")
                .setItems(ESTADOS_DISPONIBLES, (dialog, which) -> {
                    String nuevoEstado = ESTADOS_DISPONIBLES[which];
                    actualizarEstadoCita(cita, nuevoEstado);
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void actualizarEstadoCita(CitaDTO cita, String nuevoEstado) {
        String hora = cita.getHora();
        if (hora != null && hora.length() == 5) {
            hora = hora + ":00";
        }

        CitaRequest request = new CitaRequest(
                cita.getFecha(),
                hora,
                nuevoEstado,
                cita.getIdUsuario(),
                cita.getIdServicio()
        );

        progressBar.setVisibility(View.VISIBLE);
        RetrofitClient.getApiService().actualizarCita(cita.getIdCita(), request).enqueue(new Callback<CitaDTO>() {
            @Override
            public void onResponse(Call<CitaDTO> call, Response<CitaDTO> response) {
                progressBar.setVisibility(View.GONE);
                if (response.isSuccessful()) {
                    Toast.makeText(AdminActivity.this,
                            "Estado actualizado a " + nuevoEstado,
                            Toast.LENGTH_SHORT).show();
                    cargarTodasCitas();
                } else {
                    String mensaje = leerError(response, "No se pudo actualizar el estado de la cita.");
                    Toast.makeText(AdminActivity.this, mensaje, Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<CitaDTO> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(AdminActivity.this,
                        "Error de conexión al actualizar la cita.",
                        Toast.LENGTH_LONG).show();
            }
        });
    }

    private void confirmarEliminarCita(CitaDTO cita) {
        if (cita.getIdCita() == null) return;
        String cliente = (cita.getNombreUsuario() != null) ? cita.getNombreUsuario() : "este cliente";

        new AlertDialog.Builder(this)
                .setTitle("Eliminar cita")
                .setMessage("¿Eliminar la cita de " + cliente + " del " + cita.getFecha() + "?")
                .setNegativeButton("No", null)
                .setPositiveButton("Sí, eliminar", (dialog, which) -> eliminarCita(cita.getIdCita()))
                .show();
    }

    private void eliminarCita(Long idCita) {
        progressBar.setVisibility(View.VISIBLE);
        RetrofitClient.getApiService().borrarCita(idCita).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                progressBar.setVisibility(View.GONE);
                if (response.isSuccessful()) {
                    Toast.makeText(AdminActivity.this, "Cita eliminada.", Toast.LENGTH_SHORT).show();
                    cargarTodasCitas();
                } else {
                    Toast.makeText(AdminActivity.this,
                            leerError(response, "No se pudo eliminar la cita."),
                            Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(AdminActivity.this,
                        "Error de conexión al eliminar la cita.",
                        Toast.LENGTH_LONG).show();
            }
        });
    }

    // ---------- GESTIÓN DE SERVICIOS ----------

    private void cargarServicios() {
        progressBar.setVisibility(View.VISIBLE);
        tvMensaje.setVisibility(View.GONE);

        RetrofitClient.getApiService().obtenerServicios().enqueue(new Callback<List<Servicio>>() {
            @Override
            public void onResponse(Call<List<Servicio>> call, Response<List<Servicio>> response) {
                if (mostrandoCitas) return;
                progressBar.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null) {
                    List<Servicio> servicios = response.body();
                    servicioAdminAdapter.setServicios(servicios);
                    if (servicios.isEmpty()) {
                        tvMensaje.setText("Aún no hay servicios creados.");
                        tvMensaje.setVisibility(View.VISIBLE);
                    }
                } else {
                    tvMensaje.setText(leerError(response, "No se pudieron cargar los servicios."));
                    tvMensaje.setVisibility(View.VISIBLE);
                }
            }

            @Override
            public void onFailure(Call<List<Servicio>> call, Throwable t) {
                if (mostrandoCitas) return;
                progressBar.setVisibility(View.GONE);
                tvMensaje.setText("Error de conexión con el servidor.\n(" + t.getClass().getSimpleName() + ")");
                tvMensaje.setVisibility(View.VISIBLE);
            }
        });
    }

    private void mostrarDialogoServicio(Servicio servicioExistente) {
        boolean esEdicion = (servicioExistente != null);
        View vistaFormulario = LayoutInflater.from(this).inflate(R.layout.dialog_servicio, null);

        TextInputEditText etNombre = vistaFormulario.findViewById(R.id.etDialogServicioNombre);
        TextInputEditText etDescripcion = vistaFormulario.findViewById(R.id.etDialogServicioDescripcion);
        TextInputEditText etPrecio = vistaFormulario.findViewById(R.id.etDialogServicioPrecio);
        TextInputEditText etDuracion = vistaFormulario.findViewById(R.id.etDialogServicioDuracion);

        if (esEdicion) {
            etNombre.setText(servicioExistente.getNombre());
            etDescripcion.setText(servicioExistente.getDescripcion());
            etPrecio.setText(String.format(Locale.US, "%.2f", servicioExistente.getPrecio()));
            etDuracion.setText(String.valueOf(servicioExistente.getDuracionMinutos()));
        }

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(esEdicion ? "Editar servicio" : "Nuevo servicio")
                .setView(vistaFormulario)
                .setNegativeButton("Cancelar", null)
                .setPositiveButton("Guardar", null)
                .create();

        dialog.setOnShowListener(d -> {
            Button btnGuardar = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
            btnGuardar.setOnClickListener(v -> {
                String nombre = obtenerTexto(etNombre);
                String descripcion = obtenerTexto(etDescripcion);
                String precioTexto = obtenerTexto(etPrecio).replace(",", ".");
                String duracionTexto = obtenerTexto(etDuracion);

                if (nombre.isEmpty()) {
                    etNombre.setError("Escribe el nombre");
                    etNombre.requestFocus();
                    return;
                }

                double precio;
                try {
                    precio = Double.parseDouble(precioTexto);
                    if (precio <= 0) {
                        etPrecio.setError("Debe ser mayor que 0");
                        etPrecio.requestFocus();
                        return;
                    }
                } catch (NumberFormatException e) {
                    etPrecio.setError("Introduce un precio válido");
                    etPrecio.requestFocus();
                    return;
                }

                int duracion;
                try {
                    duracion = Integer.parseInt(duracionTexto);
                    if (duracion <= 0) {
                        etDuracion.setError("Debe ser mayor que 0");
                        etDuracion.requestFocus();
                        return;
                    }
                } catch (NumberFormatException e) {
                    etDuracion.setError("Introduce minutos válidos");
                    etDuracion.requestFocus();
                    return;
                }

                Servicio datos = new Servicio(nombre, descripcion, precio, duracion);
                dialog.dismiss();

                if (esEdicion) {
                    actualizarServicio(servicioExistente.getIdServicio(), datos);
                } else {
                    crearServicio(datos);
                }
            });
        });

        dialog.show();
    }

    private void crearServicio(Servicio servicio) {
        progressBar.setVisibility(View.VISIBLE);
        RetrofitClient.getApiService().crearServicio(servicio).enqueue(new Callback<Servicio>() {
            @Override
            public void onResponse(Call<Servicio> call, Response<Servicio> response) {
                progressBar.setVisibility(View.GONE);
                if (response.isSuccessful()) {
                    Toast.makeText(AdminActivity.this, "Servicio creado.", Toast.LENGTH_SHORT).show();
                    cargarServicios();
                } else {
                    Toast.makeText(AdminActivity.this,
                            leerError(response, "No se pudo crear el servicio."),
                            Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<Servicio> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(AdminActivity.this,
                        "Error de conexión al crear el servicio.",
                        Toast.LENGTH_LONG).show();
            }
        });
    }

    private void actualizarServicio(Long idServicio, Servicio servicio) {
        if (idServicio == null) return;
        progressBar.setVisibility(View.VISIBLE);
        RetrofitClient.getApiService().actualizarServicio(idServicio, servicio).enqueue(new Callback<Servicio>() {
            @Override
            public void onResponse(Call<Servicio> call, Response<Servicio> response) {
                progressBar.setVisibility(View.GONE);
                if (response.isSuccessful()) {
                    Toast.makeText(AdminActivity.this, "Servicio actualizado.", Toast.LENGTH_SHORT).show();
                    cargarServicios();
                } else {
                    Toast.makeText(AdminActivity.this,
                            leerError(response, "No se pudo actualizar el servicio."),
                            Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<Servicio> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(AdminActivity.this,
                        "Error de conexión al actualizar el servicio.",
                        Toast.LENGTH_LONG).show();
            }
        });
    }

    private void confirmarBorrarServicio(Servicio servicio) {
        if (servicio.getIdServicio() == null) return;
        new AlertDialog.Builder(this)
                .setTitle("Borrar servicio")
                .setMessage("¿Seguro que quieres borrar \"" + servicio.getNombre() + "\"?")
                .setNegativeButton("Cancelar", null)
                .setPositiveButton("Sí, borrar", (dialog, which) -> borrarServicio(servicio.getIdServicio()))
                .show();
    }

    private void borrarServicio(Long idServicio) {
        progressBar.setVisibility(View.VISIBLE);
        RetrofitClient.getApiService().borrarServicio(idServicio).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                progressBar.setVisibility(View.GONE);
                if (response.isSuccessful()) {
                    Toast.makeText(AdminActivity.this, "Servicio borrado.", Toast.LENGTH_SHORT).show();
                    cargarServicios();
                } else {
                    Toast.makeText(AdminActivity.this,
                            leerError(response, "No se pudo borrar. Comprueba si tiene citas asociadas."),
                            Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(AdminActivity.this,
                        "Error de conexión al borrar el servicio.",
                        Toast.LENGTH_LONG).show();
            }
        });
    }

    private String obtenerTexto(TextInputEditText campo) {
        return (campo.getText() != null) ? campo.getText().toString().trim() : "";
    }

    private String leerError(Response<?> response, String porDefecto) {
        try {
            if (response.errorBody() != null) {
                String texto = response.errorBody().string();
                if (!texto.isEmpty()) return texto;
            }
        } catch (IOException ignored) { }
        return porDefecto;
    }
}