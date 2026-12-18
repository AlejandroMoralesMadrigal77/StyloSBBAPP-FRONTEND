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

public class CitaAdapter extends RecyclerView.Adapter<CitaAdapter.CitaViewHolder> {

    public interface OnCancelarClickListener {
        void onCancelarClick(CitaDTO cita);
    }

    private List<CitaDTO> listaCitas = new ArrayList<>();
    private final OnCancelarClickListener listener;

    public CitaAdapter(OnCancelarClickListener listener) {
        this.listener = listener;
    }

    public void setCitas(List<CitaDTO> citas) {
        this.listaCitas = (citas != null) ? citas : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public CitaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_cita, parent, false);
        return new CitaViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CitaViewHolder holder, int position) {
        CitaDTO cita = listaCitas.get(position);

        String servicio = (cita.getNombreServicio() != null) ? cita.getNombreServicio() : "Servicio";
        String fecha = formatearFecha(cita.getFecha());
        String hora = formatearHora(cita.getHora());
        String estado = (cita.getEstado() != null && !cita.getEstado().isEmpty())
                ? cita.getEstado().toUpperCase()
                : "PENDIENTE";

        holder.tvServicio.setText(servicio);
        holder.tvFechaHora.setText(fecha + " · " + hora);
        holder.tvEstado.setText(estado);
        aplicarEstiloEstado(holder.tvEstado, estado);

        // Si ya figura como cancelada o completada, ocultamos el botón de cancelar
        if ("CANCELADA".equals(estado) || "COMPLETADA".equals(estado) || "REALIZADA".equals(estado)) {
            holder.btnCancelar.setVisibility(View.GONE);
        } else {
            holder.btnCancelar.setVisibility(View.VISIBLE);
            holder.btnCancelar.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onCancelarClick(cita);
                }
            });
        }
    }

    @Override
    public int getItemCount() {
        return listaCitas.size();
    }

    private String formatearFecha(String fechaIso) {
        if (fechaIso != null && fechaIso.length() == 10 && fechaIso.charAt(4) == '-') {
            // "2026-12-22" -> "22/12/2026"
            return fechaIso.substring(8, 10) + "/"
                    + fechaIso.substring(5, 7) + "/"
                    + fechaIso.substring(0, 4);
        }
        return (fechaIso != null) ? fechaIso : "";
    }

    private String formatearHora(String horaCompleta) {
        if (horaCompleta != null && horaCompleta.length() >= 5) {
            // "10:30:00" -> "10:30"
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
            default: // PENDIENTE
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

    static class CitaViewHolder extends RecyclerView.ViewHolder {
        final TextView tvServicio, tvFechaHora, tvEstado;
        final MaterialButton btnCancelar;

        CitaViewHolder(@NonNull View itemView) {
            super(itemView);
            tvServicio = itemView.findViewById(R.id.tvCitaServicio);
            tvFechaHora = itemView.findViewById(R.id.tvCitaFechaHora);
            tvEstado = itemView.findViewById(R.id.tvCitaEstado);
            btnCancelar = itemView.findViewById(R.id.btnCancelarCita);
        }
    }
}