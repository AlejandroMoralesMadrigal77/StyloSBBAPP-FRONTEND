package com.example.stylosbbapp.util;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.stylosbbapp.model.Usuario;

public class SessionManager {

    private static final String PREF_NAME = "stylosbb_session";
    private static final String KEY_ID = "id_usuario";
    private static final String KEY_NOMBRE = "nombre";
    private static final String KEY_EMAIL = "email";
    private static final String KEY_ROL = "rol";

    private final SharedPreferences prefs;

    public SessionManager(Context context) {
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public void guardarUsuario(Usuario usuario) {
        long id = (usuario.getIdUsuario() != null) ? usuario.getIdUsuario() : -1L;
        prefs.edit()
                .putLong(KEY_ID, id)
                .putString(KEY_NOMBRE, usuario.getNombre())
                .putString(KEY_EMAIL, usuario.getEmail())
                .putString(KEY_ROL, usuario.getRol())
                .apply();
    }

    public Long getIdUsuario() {
        return prefs.getLong(KEY_ID, -1L);
    }

    public String getNombre() {
        return prefs.getString(KEY_NOMBRE, "");
    }

    public String getEmail() {
        return prefs.getString(KEY_EMAIL, "");
    }

    public String getRol() {
        return prefs.getString(KEY_ROL, "");
    }

    public boolean haySesionActiva() {
        return getIdUsuario() != -1L;
    }

    public void cerrarSesion() {
        prefs.edit().clear().apply();
    }
}