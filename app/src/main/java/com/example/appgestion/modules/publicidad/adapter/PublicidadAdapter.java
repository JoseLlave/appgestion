// modules/publicidad/adapter/PublicidadAdapter.java
package com.example.appgestion.modules.publicidad.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.appgestion.R;
import com.example.appgestion.modules.publicidad.model.PublicidadModel;
import java.util.List;

public class PublicidadAdapter extends RecyclerView.Adapter<PublicidadAdapter.PublicidadViewHolder> {
    private List<PublicidadModel> publicidades;
    private OnPublicidadClickListener listener;

    public interface OnPublicidadClickListener {
        void onPublicidadClick(PublicidadModel publicidad);
    }

    public PublicidadAdapter(List<PublicidadModel> publicidades, OnPublicidadClickListener listener) {
        this.publicidades = publicidades;
        this.listener = listener;
    }

    @NonNull
    @Override
    public PublicidadViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_publicidad, parent, false);
        return new PublicidadViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PublicidadViewHolder holder, int position) {
        PublicidadModel publicidad = publicidades.get(position);
        holder.bind(publicidad, listener);
    }

    @Override
    public int getItemCount() {
        return publicidades.size();
    }

    public void updateList(List<PublicidadModel> newPublicidades) {
        publicidades = newPublicidades;
        notifyDataSetChanged();
    }

    static class PublicidadViewHolder extends RecyclerView.ViewHolder {
        TextView txtCodigoItemPubli, txtDescripcionItemPubli, txtEstadoItemPubli;

        public PublicidadViewHolder(@NonNull View itemView) {
            super(itemView);
            txtCodigoItemPubli = itemView.findViewById(R.id.txtCodigoItemPubli);
            txtDescripcionItemPubli = itemView.findViewById(R.id.txtDescripcionItemPubli);
            txtEstadoItemPubli = itemView.findViewById(R.id.txtEstadoItemPubli);
        }

        public void bind(PublicidadModel publicidad, OnPublicidadClickListener listener) {
            txtCodigoItemPubli.setText(publicidad.getCodigo());
            txtDescripcionItemPubli.setText(publicidad.getNombre());

            // Configurar estado
            String estado = publicidad.getEstadoRegistro();
            if ("A".equals(estado)) {
                txtEstadoItemPubli.setText("Activo");
                txtEstadoItemPubli.setBackgroundColor(itemView.getContext().getColor(R.color.gold));
            } else if ("I".equals(estado)) {
                txtEstadoItemPubli.setText("Inactivo");
                txtEstadoItemPubli.setBackgroundColor(itemView.getContext().getColor(R.color.gray));
            } else {
                txtEstadoItemPubli.setText("Eliminado");
                txtEstadoItemPubli.setBackgroundColor(itemView.getContext().getColor(R.color.red));
            }

            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onPublicidadClick(publicidad);
                }
            });
        }
    }
}