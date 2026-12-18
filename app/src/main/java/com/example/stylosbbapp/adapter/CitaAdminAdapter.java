package com.example.stylosbbapp.adapter;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.stylosbbapp.R;
import com.example.stylosbbapp.model.CitaDTO;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class CitaAdminAdapter extends RecyclerView.Adapter<CitaAdminAdapter.CitaAdminViewHolder> {

    public interface OnAdminCitaActionListener {
        void onCambiarEstadoClick(CitaDTO cita);
        void onEliminarCitaClick(CitaDTO cita);
    }

    private List<CitaDTO> listaCitas = new ArrayList<>();
    private final OnAdminCitaActionListener listener;

    public CitaAdminAdapter(OnAdminCitaActionListener listener) {
        this.listener = listener;
    }

    public void setCitas(List<CitaDTO> citas) {
        this.listaCitas = (citas != null) ? citas : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public CitaAdminViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_cita_admin, parent, false);
        return new CitaAdminViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CitaAdminViewHolder holder, int position) {
        CitaDTO cita = listaCitas.get(position);

        String servicio = (cita.getNombreServicio() != null) ? cita.getNombreServicio() : "Servicio";
        String cliente = (cita.getNombreUsuario() != null) ? cita.getNombreUsuario() : "Sin cliente";
        String fecha = formatearFecha(cita.getFecha());
        String hora = formatearHora(cita.getHora());
        String estado = (cita.getEstado() != null && !cita.getEstado().isEmpty())
                ? cita.getEstado().toUpperCase(Locale.ROOT)
                : "PENDIENTE";

        holder.tvServicio.setText(servicio);
        holder.tvCliente.setText("Cliente: " + cliente);
        holder.tvFechaHora.setText(fecha + " · " + hora);
        holder.tvEstado.setText(estado);
        aplicarEstiloEstado(holder.tvEstado, estado);

        holder.btnEstado.setOnClickListener(v -> {
            if (listener != null) listener.onCambiarEstadoClick(cita);
        });
        holder.btnEliminar.setOnClickListener(v -> {
            if (listener != null) listener.onEliminarCitaClick(cita);
        });
    }

    @Override
    public int getItemCount() {
        return listaCitas.size();
    }

    private String formatearFecha(String fechaIso) {
        if (fechaIso != null && fechaIso.length() == 10 && fechaIso.charAt(4) == '-') {
            return fechaIso.substring(8, 10) + "/"
                    + fechaIso.substring(5, 7) + "/"
                    + fechaIso.substring(0, 4);
        }
        return (fechaIso != null) ? fechaIso : "";
    }

    private String formatearHora(String horaCompleta) {
        if (horaCompleta != null && horaCompleta.length() >= 5) {
            return horaCompleta.substring(0, 5);
        }
        return (horaCompleta != null) ? horaCompleta : "";
    }

    private void aplicarEstiloEstado(TextView tvEstado, String estado) {
        int colorFondo;
        int colorTexto;

        switch (estado) {
            case "CONFIRMADA":
                colorFondo = Color.parseColor("#E4EFEA");
                colorTexto = Color.parseColor("#3D6357");
                break;
            case "CANCELADA":
                colorFondo = Color.parseColor("#FBE9E9");
                colorTexto = Color.parseColor("#A63A3A");
                break;
            case "COMPLETADA":
            case "REALIZADA":
                colorFondo = Color.parseColor("#EAEAEA");
                colorTexto = Color.parseColor("#555555");
                break;
            default:
                colorFondo = Color.parseColor("#F6EFE0");
                colorTexto = Color.parseColor("#8F6A16");
                break;
        }

        float densidad = tvEstado.getResources().getDisplayMetrics().density;
        GradientDrawable fondo = new GradientDrawable();
        fondo.setCornerRadius(12f * densidad);
        fondo.setColor(colorFondo);
        tvEstado.setBackground(fondo);
        tvEstado.setTextColor(colorTexto);
    }

    static class CitaAdminViewHolder extends RecyclerView.ViewHolder {
        final TextView tvServicio, tvCliente, tvFechaHora, tvEstado;
        final MaterialButton btnEstado, btnEliminar;

        CitaAdminViewHolder(@NonNull View itemView) {
            super(itemView);
            tvServicio = itemView.findViewById(R.id.tvAdminCitaServicio);
            tvCliente = itemView.findViewById(R.id.tvAdminCitaCliente);
            tvFechaHora = itemView.findViewById(R.id.tvAdminCitaFechaHora);
            tvEstado = itemView.findViewById(R.id.tvAdminCitaEstado);
            btnEstado = itemView.findViewById(R.id.btnAdminCambiarEstado);
            btnEliminar = itemView.findViewById(R.id.btnAdminEliminarCita);
        }
    }
}