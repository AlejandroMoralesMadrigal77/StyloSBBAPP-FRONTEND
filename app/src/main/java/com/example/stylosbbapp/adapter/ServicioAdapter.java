package com.example.stylosbbapp.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.stylosbbapp.R;
import com.example.stylosbbapp.model.Servicio;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ServicioAdapter extends RecyclerView.Adapter<ServicioAdapter.ServicioViewHolder> {

    public interface OnReservarClickListener {
        void onReservarClick(Servicio servicio);
    }

    private List<Servicio> listaServicios = new ArrayList<>();
    private final OnReservarClickListener listener;

    public ServicioAdapter(OnReservarClickListener listener) {
        this.listener = listener;
    }

    public void setServicios(List<Servicio> servicios) {
        this.listaServicios = (servicios != null) ? servicios : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ServicioViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_servicio, parent, false);
        return new ServicioViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ServicioViewHolder holder, int position) {
        Servicio servicio = listaServicios.get(position);
        String nombre = (servicio.getNombre() != null) ? servicio.getNombre() : "Servicio";

        holder.tvNombre.setText(nombre);
        holder.tvDescripcion.setText(
                servicio.getDescripcion() != null ? servicio.getDescripcion() : ""
        );

        double precio = servicio.getPrecio();
        if (precio == Math.floor(precio)) {
            holder.tvPrecio.setText(String.format(Locale.getDefault(), "%.0f €", precio));
        } else {
            holder.tvPrecio.setText(String.format(Locale.getDefault(), "%.2f €", precio));
        }

        holder.tvDuracion.setText("Duración: " + servicio.getDuracionMinutos() + " min");
        holder.ivIcono.setImageResource(elegirIcono(nombre));

        View.OnClickListener accion = v -> {
            if (listener != null) {
                listener.onReservarClick(servicio);
            }
        };
        holder.btnReservar.setOnClickListener(accion);
        holder.itemView.setOnClickListener(accion);
    }

    private int elegirIcono(String nombreServicio) {
        String lower = nombreServicio.toLowerCase(Locale.ROOT);
        if (lower.contains("mecha") || lower.contains("balayage") || lower.contains("reflejo") || lower.contains("babylight")) {
            return R.drawable.ic_servicio_mechas;
        }
        if (lower.contains("tinte") || lower.contains("color") || lower.contains("matiz")) {
            return R.drawable.ic_servicio_tinte;
        }
        if (lower.contains("peinado") || lower.contains("secado") || lower.contains("plancha") || lower.contains("recogido")) {
            return R.drawable.ic_servicio_cepillo;
        }
        return R.drawable.ic_servicio_tijeras;
    }

    @Override
    public int getItemCount() {
        return listaServicios.size();
    }

    static class ServicioViewHolder extends RecyclerView.ViewHolder {
        final TextView tvNombre, tvDescripcion, tvPrecio, tvDuracion;
        final ImageView ivIcono;
        final MaterialButton btnReservar;

        ServicioViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNombre = itemView.findViewById(R.id.tvNombreServicio);
            tvDescripcion = itemView.findViewById(R.id.tvDescripcionServicio);
            tvPrecio = itemView.findViewById(R.id.tvPrecioServicio);
            tvDuracion = itemView.findViewById(R.id.tvDuracionServicio);
            ivIcono = itemView.findViewById(R.id.ivIconoServicio);
            btnReservar = itemView.findViewById(R.id.btnReservarServicio);
        }
    }
}