// modules/zonas/adapter/ZonaDialogAdapter.java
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

public class ZonaDialogAdapter extends RecyclerView.Adapter<ZonaDialogAdapter.ZonaDialogViewHolder> {
    private List<Zona> zonas;
    private OnZonaDialogClickListener listener;

    public interface OnZonaDialogClickListener {
        void onZonaDialogClick(Zona zona);
    }

    public ZonaDialogAdapter(List<Zona> zonas, OnZonaDialogClickListener listener) {
        this.zonas = zonas;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ZonaDialogViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_dialog_zonas, parent, false);
        return new ZonaDialogViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ZonaDialogViewHolder holder, int position) {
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

    static class ZonaDialogViewHolder extends RecyclerView.ViewHolder {
        TextView txtCodigoZonaItem, txtNombreZonaItem;

        public ZonaDialogViewHolder(@NonNull View itemView) {
            super(itemView);
            txtCodigoZonaItem = itemView.findViewById(R.id.txtCodigoZonaItem);
            txtNombreZonaItem = itemView.findViewById(R.id.txtNombreZonaItem);
        }

        public void bind(Zona zona, OnZonaDialogClickListener listener) {
            txtCodigoZonaItem.setText(zona.getCodigo());
            txtNombreZonaItem.setText(zona.getNombre());

            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onZonaDialogClick(zona);
                }
            });
        }
    }
}