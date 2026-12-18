package com.example.stylosbbapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.stylosbbapp.adapter.ServicioAdapter;
import com.example.stylosbbapp.model.Servicio;
import com.example.stylosbbapp.network.RetrofitClient;
import com.example.stylosbbapp.util.SessionManager;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CatalogoActivity extends AppCompatActivity {

    private SessionManager sessionManager;
    private ServicioAdapter servicioAdapter;
    private ProgressBar progressBar;
    private TextView tvMensaje;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_catalogo);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        sessionManager = new SessionManager(this);

        TextView tvSaludo = findViewById(R.id.tvSaludo);
        TextView tvRolUsuario = findViewById(R.id.tvRolUsuario);
        Button btnCerrarSesion = findViewById(R.id.btnCerrarSesion);
        Button btnMisCitas = findViewById(R.id.btnMisCitas);
        progressBar = findViewById(R.id.progressBarCatalogo);
        tvMensaje = findViewById(R.id.tvMensajeCatalogo);
        RecyclerView rvServicios = findViewById(R.id.rvServicios);

        tvSaludo.setText("Hola, " + sessionManager.getNombre());
        tvRolUsuario.setText("Cuenta: " + sessionManager.getRol());

        rvServicios.setLayoutManager(new LinearLayoutManager(this));
        servicioAdapter = new ServicioAdapter(servicio -> {
            Intent intent = new Intent(CatalogoActivity.this, ReservarCitaActivity.class);
            intent.putExtra("id_servicio", servicio.getIdServicio());
            intent.putExtra("nombre_servicio", servicio.getNombre());
            intent.putExtra("precio_servicio", servicio.getPrecio());
            intent.putExtra("duracion_servicio", servicio.getDuracionMinutos());
            startActivity(intent);

        });
        rvServicios.setAdapter(servicioAdapter);
        btnMisCitas.setOnClickListener(v -> {
            Intent intent = new Intent(CatalogoActivity.this, MisCitasActivity.class);
            startActivity(intent);
        });

        btnCerrarSesion.setOnClickListener(v -> {
            sessionManager.cerrarSesion();
            Intent intent = new Intent(CatalogoActivity.this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });

        cargarServicios();
    }

    private void cargarServicios() {
        progressBar.setVisibility(View.VISIBLE);
        tvMensaje.setVisibility(View.GONE);

        RetrofitClient.getApiService().obtenerServicios().enqueue(new Callback<List<Servicio>>() {
            @Override
            public void onResponse(Call<List<Servicio>> call, Response<List<Servicio>> response) {
                progressBar.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null) {
                    List<Servicio> servicios = response.body();
                    if (servicios.isEmpty()) {
                        tvMensaje.setText("Todavía no hay servicios disponibles.");
                        tvMensaje.setVisibility(View.VISIBLE);
                    } else {
                        servicioAdapter.setServicios(servicios);
                    }
                } else {
                    tvMensaje.setText("No se pudieron cargar los servicios (código " + response.code() + ").");
                    tvMensaje.setVisibility(View.VISIBLE);
                }
            }

            @Override
            public void onFailure(Call<List<Servicio>> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                tvMensaje.setText("Error de conexión con el servidor:\n"
                        + t.getClass().getSimpleName() + ": " + t.getMessage());
                tvMensaje.setVisibility(View.VISIBLE);
            }
        });
    }
}