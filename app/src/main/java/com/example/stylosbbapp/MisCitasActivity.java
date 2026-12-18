package com.example.stylosbbapp;

import android.os.Bundle;
import android.view.View;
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

import com.example.stylosbbapp.adapter.CitaAdapter;
import com.example.stylosbbapp.model.CitaDTO;
import com.example.stylosbbapp.network.RetrofitClient;
import com.example.stylosbbapp.util.SessionManager;
import com.google.android.material.button.MaterialButton;

import java.io.IOException;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MisCitasActivity extends AppCompatActivity {

    private SessionManager sessionManager;
    private CitaAdapter citaAdapter;
    private ProgressBar progressBar;
    private TextView tvMensaje;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_mis_citas);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        sessionManager = new SessionManager(this);
        if (sessionManager.getIdUsuario() == -1L) {
            Toast.makeText(this, "Sesión no válida. Vuelve a iniciar sesión.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        TextView tvVolver = findViewById(R.id.tvVolverMisCitas);
        MaterialButton btnNuevaReserva = findViewById(R.id.btnNuevaReserva);
        progressBar = findViewById(R.id.progressBarMisCitas);
        tvMensaje = findViewById(R.id.tvMensajeMisCitas);
        RecyclerView rvMisCitas = findViewById(R.id.rvMisCitas);

        tvVolver.setOnClickListener(v -> finish());
        btnNuevaReserva.setOnClickListener(v -> finish());

        rvMisCitas.setLayoutManager(new LinearLayoutManager(this));
        citaAdapter = new CitaAdapter(this::confirmarCancelacion);
        rvMisCitas.setAdapter(citaAdapter);

        cargarMisCitas();
    }

    private void cargarMisCitas() {
        progressBar.setVisibility(View.VISIBLE);
        tvMensaje.setVisibility(View.GONE);

        Long idUsuario = sessionManager.getIdUsuario();
        RetrofitClient.getApiService().obtenerCitasPorUsuario(idUsuario).enqueue(new Callback<List<CitaDTO>>() {
            @Override
            public void onResponse(Call<List<CitaDTO>> call, Response<List<CitaDTO>> response) {
                progressBar.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null) {
                    List<CitaDTO> citas = response.body();
                    citaAdapter.setCitas(citas);
                    if (citas.isEmpty()) {
                        tvMensaje.setText("Aún no tienes ninguna cita reservada.");
                        tvMensaje.setVisibility(View.VISIBLE);
                    }
                } else {
                    String mensaje = leerError(response, "No se pudieron cargar tus citas.");
                    tvMensaje.setText(mensaje);
                    tvMensaje.setVisibility(View.VISIBLE);
                }
            }

            @Override
            public void onFailure(Call<List<CitaDTO>> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                tvMensaje.setText("Error de conexión con el servidor.\n(" + t.getClass().getSimpleName() + ")");
                tvMensaje.setVisibility(View.VISIBLE);
            }
        });
    }

    private void confirmarCancelacion(CitaDTO cita) {
        if (cita.getIdCita() == null) {
            Toast.makeText(this, "No se puede cancelar esta cita.", Toast.LENGTH_SHORT).show();
            return;
        }

        String servicio = (cita.getNombreServicio() != null) ? cita.getNombreServicio() : "esta cita";
        new AlertDialog.Builder(this)
                .setTitle("Cancelar cita")
                .setMessage("¿Seguro que quieres cancelar " + servicio + " del "
                        + cita.getFecha() + "?")
                .setNegativeButton("No, mantener", null)
                .setPositiveButton("Sí, cancelar", (dialog, which) -> borrarCita(cita.getIdCita()))
                .show();
    }

    private void borrarCita(Long idCita) {
        progressBar.setVisibility(View.VISIBLE);
        RetrofitClient.getApiService().borrarCita(idCita).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                progressBar.setVisibility(View.GONE);
                if (response.isSuccessful()) {
                    Toast.makeText(MisCitasActivity.this, "Cita cancelada.", Toast.LENGTH_SHORT).show();
                    cargarMisCitas();
                } else {
                    String mensaje = leerError(response, "No se pudo cancelar la cita.");
                    Toast.makeText(MisCitasActivity.this, mensaje, Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(MisCitasActivity.this,
                        "Error de conexión al cancelar la cita.",
                        Toast.LENGTH_LONG).show();
            }
        });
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