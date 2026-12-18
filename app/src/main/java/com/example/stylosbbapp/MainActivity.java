package com.example.stylosbbapp;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.os.LocaleListCompat;
import java.util.Locale;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.util.Patterns;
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

import com.example.stylosbbapp.model.LoginRequest;
import com.example.stylosbbapp.model.Usuario;
import com.example.stylosbbapp.network.RetrofitClient;
import com.example.stylosbbapp.util.SessionManager;
import com.google.android.material.textfield.TextInputEditText;

import java.io.IOException;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {

    private TextInputEditText etEmail, etPassword;
    private Button btnLogin;
    private ProgressBar progressBar;
    private TextView tvResultado;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Locale.setDefault(Locale.forLanguageTag("es-ES"));
        LocaleListCompat idiomaActual = AppCompatDelegate.getApplicationLocales();
        Locale primerIdioma = idiomaActual.isEmpty() ? null : idiomaActual.get(0);
        if (primerIdioma == null || !"es".equals(primerIdioma.getLanguage())) {
            AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags("es-ES"));
            return;
        }

        sessionManager = new SessionManager(this);
        if (sessionManager.haySesionActiva()) {
            irAPantallaPrincipal(sessionManager.getRol());
            return;
        }

        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        progressBar = findViewById(R.id.progressBar);
        tvResultado = findViewById(R.id.tvResultado);
        TextView tvIrRegistro = findViewById(R.id.tvIrRegistro);

        btnLogin.setOnClickListener(v -> intentarLogin());
        tvIrRegistro.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, RegistroActivity.class);
            startActivity(intent);
        });
    }

    private void intentarLogin() {
        String email = obtenerTexto(etEmail);
        String password = obtenerTexto(etPassword);

        if (email.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Introduce un correo válido");
            etEmail.requestFocus();
            return;
        }
        if (password.isEmpty()) {
            etPassword.setError("Introduce tu contraseña");
            etPassword.requestFocus();
            return;
        }

        tvResultado.setVisibility(View.GONE);
        mostrarCargando(true);

        LoginRequest request = new LoginRequest(email, password);
        RetrofitClient.getApiService().login(request).enqueue(new Callback<Usuario>() {
            @Override
            public void onResponse(Call<Usuario> call, Response<Usuario> response) {
                mostrarCargando(false);
                if (response.isSuccessful() && response.body() != null) {
                    Usuario usuario = response.body();
                    sessionManager.guardarUsuario(usuario);
                    Toast.makeText(MainActivity.this,
                            "¡Hola, " + usuario.getNombre() + "!",
                            Toast.LENGTH_SHORT).show();
                    irAPantallaPrincipal(usuario.getRol());
                } else {
                    String mensaje = leerError(response, "Correo electrónico o contraseña incorrectos");
                    Toast.makeText(MainActivity.this, mensaje, Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<Usuario> call, Throwable t) {
                mostrarCargando(false);
                Log.e("LOGIN_ERROR", "Fallo: ", t);
                tvResultado.setText("Sin conexión con el servidor.\nComprueba que Spring Boot y adb reverse estén activos.\n("
                        + t.getClass().getSimpleName() + ")");
                tvResultado.setVisibility(View.VISIBLE);
            }
        });
    }

    private void irAPantallaPrincipal(String rol) {
        Intent intent;
        if ("ADMIN".equalsIgnoreCase(rol)) {
            intent = new Intent(MainActivity.this, AdminActivity.class);
        } else {
            intent = new Intent(MainActivity.this, CatalogoActivity.class);
        }
        startActivity(intent);
        finish();
    }

    private String obtenerTexto(TextInputEditText campo) {
        return (campo.getText() != null) ? campo.getText().toString().trim() : "";
    }

    private void mostrarCargando(boolean cargando) {
        progressBar.setVisibility(cargando ? View.VISIBLE : View.GONE);
        btnLogin.setEnabled(!cargando);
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