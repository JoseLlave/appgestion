// modules/zonas/adapter/ZonaAdapter.java
package com.example.appgestion.modules.zonas.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.appgestion.R;
import com.example.appgestion.modules.zonas.model.Zona;
import java.util.List;

public class ZonaAdapter extends RecyclerView.Adapter<ZonaAdapter.ZonaViewHolder> {
    private List<Zona> zonas;
    private OnZonaClickListener listener;

    public interface OnZonaClickListener {
        void onZonaClick(Zona zona);
    }

    public ZonaAdapter(List<Zona> zonas, OnZonaClickListener listener) {
        this.zonas = zonas;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ZonaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_zonas, parent, false);
        return new ZonaViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ZonaViewHolder holder, int position) {
        Zona zona = zonas.get(position);
        holder.bind(zona, listener);
    }

    @Override
    public int getItemCount() {
        return zonas.size();
    }

    public void updateList(List<Zona> newZonas) {
        zonas = newZonas;
        notifyDataSetChanged();
    }

    static class ZonaViewHolder extends RecyclerView.ViewHolder {
        TextView txtCodigoItemZona, txtDescripcionItemZona, txtEstadoItemZona;

        public ZonaViewHolder(@NonNull View itemView) {
            super(itemView);
            txtCodigoItemZona = itemView.findViewById(R.id.txtCodigoItemZona);
            txtDescripcionItemZona = itemView.findViewById(R.id.txtDescripcionItemZona);
            txtEstadoItemZona = itemView.findViewById(R.id.txtEstadoItemZona);
        }

        public void bind(Zona zona, OnZonaClickListener listener) {
            txtCodigoItemZona.setText(zona.getCodigo());
            txtDescripcionItemZona.setText(zona.getNombre());

            // Configurar estado
            String estado = zona.getEstadoRegistro();
            if ("A".equals(estado)) {
                txtEstadoItemZona.setText("Activo");
                txtEstadoItemZona.setBackgroundColor(itemView.getContext().getColor(R.color.gold));
            } else if ("I".equals(estado)) {
                txtEstadoItemZona.setText("Inactivo");
                txtEstadoItemZona.setBackgroundColor(itemView.getContext().getColor(R.color.gray));
            } else {
                txtEstadoItemZona.setText("Eliminado");
                txtEstadoItemZona.setBackgroundColor(itemView.getContext().getColor(R.color.red));
            }

            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onZonaClick(zona);
                }
            });
        }
    }
}