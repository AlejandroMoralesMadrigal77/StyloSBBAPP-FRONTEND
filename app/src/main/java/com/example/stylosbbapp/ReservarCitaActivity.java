package com.example.stylosbbapp;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.CalendarView;
import android.widget.GridLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.stylosbbapp.model.CitaDTO;
import com.example.stylosbbapp.model.CitaRequest;
import com.example.stylosbbapp.network.RetrofitClient;
import com.example.stylosbbapp.util.SessionManager;
import com.google.android.material.button.MaterialButton;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ReservarCitaActivity extends AppCompatActivity {

    // Colores inspirados en tu diseño (verde salvia, dorado oscuro y gris ocupada)
    private static final int COLOR_LIBRE = Color.parseColor("#7D9990");
    private static final int COLOR_SELECCIONADA = Color.parseColor("#8F6A16");
    private static final int COLOR_OCUPADA = Color.parseColor("#E2E2E2");
    private static final int COLOR_TEXTO_OCUPADA = Color.parseColor("#888888");

    // Franjas horarias del salón
    private static final String[] HORAS_DISPONIBLES = {
            "09:00", "10:00", "11:00",
            "11:30", "12:30", "13:30",
            "16:00", "17:00", "18:00"
    };

    private Long idServicio;
    private String fechaSeleccionada;
    private String horaSeleccionada = null;
    private final Set<String> horasOcupadas = new HashSet<>();
    private final List<MaterialButton> botonesHora = new ArrayList<>();

    private SessionManager sessionManager;
    private GridLayout gridHoras;
    private ProgressBar progressBarHoras, progressBarReserva;
    private MaterialButton btnConfirmarCita;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_reservar_cita);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        sessionManager = new SessionManager(this);

        // Recibimos los datos del servicio pulsado en el catálogo
        idServicio = getIntent().getLongExtra("id_servicio", -1L);
        String nombreServicio = getIntent().getStringExtra("nombre_servicio");
        double precioServicio = getIntent().getDoubleExtra("precio_servicio", 0.0);
        int duracionServicio = getIntent().getIntExtra("duracion_servicio", 0);

        if (idServicio == -1L) {
            Toast.makeText(this, "No se pudo cargar el servicio seleccionado.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        TextView tvVolver = findViewById(R.id.tvVolverCatalogo);
        TextView tvServicioResumen = findViewById(R.id.tvServicioResumen);
        TextView tvPrecioResumen = findViewById(R.id.tvPrecioResumen);
        TextView tvDuracionResumen = findViewById(R.id.tvDuracionResumen);
        CalendarView calendarView = findViewById(R.id.calendarView);
        gridHoras = findViewById(R.id.gridHoras);
        progressBarHoras = findViewById(R.id.progressBarHoras);
        progressBarReserva = findViewById(R.id.progressBarReserva);
        btnConfirmarCita = findViewById(R.id.btnConfirmarCita);

        tvServicioResumen.setText(nombreServicio != null ? nombreServicio : "Servicio");
        tvPrecioResumen.setText(String.format(Locale.getDefault(), "%.2f €", precioServicio));
        tvDuracionResumen.setText("Duración: " + duracionServicio + " min");

        tvVolver.setOnClickListener(v -> finish());

        // Impedir elegir fechas pasadas
        calendarView.setMinDate(System.currentTimeMillis() - 1000);

        // Fecha inicial: hoy
        Calendar hoy = Calendar.getInstance();
        fechaSeleccionada = formatearFecha(
                hoy.get(Calendar.YEAR),
                hoy.get(Calendar.MONTH),
                hoy.get(Calendar.DAY_OF_MONTH)
        );

        crearBotonesHora();
        cargarHorasOcupadas(fechaSeleccionada);

        calendarView.setOnDateChangeListener((view, year, month, dayOfMonth) -> {
            fechaSeleccionada = formatearFecha(year, month, dayOfMonth);
            horaSeleccionada = null;
            cargarHorasOcupadas(fechaSeleccionada);
        });

        btnConfirmarCita.setOnClickListener(v -> confirmarCita());
    }

    private void crearBotonesHora() {
        gridHoras.removeAllViews();
        botonesHora.clear();

        int margenPx = dpToPx(5);
        int alturaPx = dpToPx(44);
        int radioPx = dpToPx(12);

        for (String hora : HORAS_DISPONIBLES) {
            MaterialButton btn = new MaterialButton(this);
            btn.setText(hora);
            btn.setTextSize(15f);
            btn.setAllCaps(false);
            btn.setCornerRadius(radioPx);
            btn.setInsetTop(0);
            btn.setInsetBottom(0);
            btn.setPadding(0, 0, 0, 0);

            GridLayout.LayoutParams params = new GridLayout.LayoutParams();
            params.width = 0;
            params.height = alturaPx;
            params.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
            params.setMargins(margenPx, margenPx, margenPx, margenPx);
            btn.setLayoutParams(params);

            btn.setOnClickListener(v -> {
                if (horasOcupadas.contains(hora)) return;
                horaSeleccionada = hora;
                actualizarColoresHoras();
            });

            botonesHora.add(btn);
            gridHoras.addView(btn);
        }
        actualizarColoresHoras();
    }

    private void actualizarColoresHoras() {
        for (int i = 0; i < HORAS_DISPONIBLES.length; i++) {
            String hora = HORAS_DISPONIBLES[i];
            MaterialButton btn = botonesHora.get(i);

            if (horasOcupadas.contains(hora)) {
                btn.setEnabled(false);
                btn.setBackgroundTintList(ColorStateList.valueOf(COLOR_OCUPADA));
                btn.setTextColor(COLOR_TEXTO_OCUPADA);
            } else if (hora.equals(horaSeleccionada)) {
                btn.setEnabled(true);
                btn.setBackgroundTintList(ColorStateList.valueOf(COLOR_SELECCIONADA));
                btn.setTextColor(Color.WHITE);
            } else {
                btn.setEnabled(true);
                btn.setBackgroundTintList(ColorStateList.valueOf(COLOR_LIBRE));
                btn.setTextColor(Color.WHITE);
            }
        }
    }

    private void cargarHorasOcupadas(String fecha) {
        progressBarHoras.setVisibility(View.VISIBLE);
        horasOcupadas.clear();
        actualizarColoresHoras();

        RetrofitClient.getApiService().obtenerCitasPorFecha(fecha).enqueue(new Callback<List<CitaDTO>>() {
            @Override
            public void onResponse(Call<List<CitaDTO>> call, Response<List<CitaDTO>> response) {
                progressBarHoras.setVisibility(View.GONE);
                horasOcupadas.clear();
                if (response.isSuccessful() && response.body() != null) {
                    for (CitaDTO cita : response.body()) {
                        if (cita.getHora() != null && cita.getHora().length() >= 5) {
                            // "10:30:00" -> "10:30"
                            horasOcupadas.add(cita.getHora().substring(0, 5));
                        }
                    }
                    if (horaSeleccionada != null && horasOcupadas.contains(horaSeleccionada)) {
                        horaSeleccionada = null;
                    }
                }
                actualizarColoresHoras();
            }

            @Override
            public void onFailure(Call<List<CitaDTO>> call, Throwable t) {
                progressBarHoras.setVisibility(View.GONE);
                Toast.makeText(ReservarCitaActivity.this,
                        "No se pudieron consultar las horas ocupadas.",
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void confirmarCita() {
        if (horaSeleccionada == null) {
            Toast.makeText(this, "Selecciona una hora libre antes de confirmar.", Toast.LENGTH_SHORT).show();
            return;
        }
        Long idUsuario = sessionManager.getIdUsuario();
        if (idUsuario == -1L) {
            Toast.makeText(this, "Sesión caducada. Vuelve a iniciar sesión.", Toast.LENGTH_SHORT).show();
            return;
        }

        // Enviamos en formato "HH:mm:ss" igual que en las pruebas de Postman
        CitaRequest request = new CitaRequest(
                fechaSeleccionada,
                horaSeleccionada + ":00",
                idUsuario,
                idServicio
        );

        progressBarReserva.setVisibility(View.VISIBLE);
        btnConfirmarCita.setEnabled(false);

        RetrofitClient.getApiService().crearCita(request).enqueue(new Callback<CitaDTO>() {
            @Override
            public void onResponse(Call<CitaDTO> call, Response<CitaDTO> response) {
                progressBarReserva.setVisibility(View.GONE);
                btnConfirmarCita.setEnabled(true);

                if (response.isSuccessful() && response.body() != null) {
                    Toast.makeText(ReservarCitaActivity.this,
                            "¡Cita confirmada para el " + fechaSeleccionada + " a las " + horaSeleccionada + "!",
                            Toast.LENGTH_LONG).show();
                    finish();
                } else {
                    String mensaje = leerError(response, "No se pudo reservar esa hora.");
                    Toast.makeText(ReservarCitaActivity.this, mensaje, Toast.LENGTH_LONG).show();
                    cargarHorasOcupadas(fechaSeleccionada);
                }
            }

            @Override
            public void onFailure(Call<CitaDTO> call, Throwable t) {
                progressBarReserva.setVisibility(View.GONE);
                btnConfirmarCita.setEnabled(true);
                Toast.makeText(ReservarCitaActivity.this,
                        "Error de conexión al guardar la cita.",
                        Toast.LENGTH_LONG).show();
            }
        });
    }

    private String formatearFecha(int year, int monthZeroBased, int day) {
        return String.format(Locale.US, "%04d-%02d-%02d", year, monthZeroBased + 1, day);
    }

    private int dpToPx(int dp) {
        return Math.round(dp * getResources().getDisplayMetrics().density);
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