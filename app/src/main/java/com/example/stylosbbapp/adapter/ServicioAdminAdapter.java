package com.example.stylosbbapp.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.stylosbbapp.R;
import com.example.stylosbbapp.model.Servicio;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ServicioAdminAdapter extends RecyclerView.Adapter<ServicioAdminAdapter.ServicioAdminViewHolder> {

    public interface OnAdminServicioActionListener {
        void onEditarServicioClick(Servicio servicio);
        void onBorrarServicioClick(Servicio servicio);
    }

    private List<Servicio> listaServicios = new ArrayList<>();
    private final OnAdminServicioActionListener listener;

    public ServicioAdminAdapter(OnAdminServicioActionListener listener) {
        this.listener = listener;
    }

    public void setServicios(List<Servicio> servicios) {
        this.listaServicios = (servicios != null) ? servicios : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ServicioAdminViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_servicio_admin, parent, false);
        return new ServicioAdminViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ServicioAdminViewHolder holder, int position) {
        Servicio servicio = listaServicios.get(position);
        holder.tvNombre.setText(servicio.getNombre());
        holder.tvDescripcion.setText(
                servicio.getDescripcion() != null ? servicio.getDescripcion() : ""
        );
        holder.tvPrecio.setText(String.format(Locale.getDefault(), "%.2f €", servicio.getPrecio()));
        holder.tvDuracion.setText("Duración: " + servicio.getDuracionMinutos() + " min");

        holder.btnEditar.setOnClickListener(v -> {
            if (listener != null) listener.onEditarServicioClick(servicio);
        });
        holder.btnBorrar.setOnClickListener(v -> {
            if (listener != null) listener.onBorrarServicioClick(servicio);
        });
    }

    @Override
    public int getItemCount() {
        return listaServicios.size();
    }

    static class ServicioAdminViewHolder extends RecyclerView.ViewHolder {
        final TextView tvNombre, tvDescripcion, tvPrecio, tvDuracion;
        final MaterialButton btnEditar, btnBorrar;

        ServicioAdminViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNombre = itemView.findViewById(R.id.tvAdminServicioNombre);
            tvDescripcion = itemView.findViewById(R.id.tvAdminServicioDescripcion);
            tvPrecio = itemView.findViewById(R.id.tvAdminServicioPrecio);
            tvDuracion = itemView.findViewById(R.id.tvAdminServicioDuracion);
            btnEditar = itemView.findViewById(R.id.btnAdminEditarServicio);
            btnBorrar = itemView.findViewById(R.id.btnAdminBorrarServicio);
        }
    }
}