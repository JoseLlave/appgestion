// modules/departamentos/adapter/DepartamentoAdapter.java
package com.example.appgestion.modules.departamentos.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.appgestion.R;
import com.example.appgestion.modules.departamentos.model.Departamento;
import java.util.List;

public class DepartamentoAdapter extends RecyclerView.Adapter<DepartamentoAdapter.DepartamentoViewHolder> {
    private List<Departamento> departamentos;
    private OnDepartamentoClickListener listener;

    public interface OnDepartamentoClickListener {
        void onDepartamentoClick(Departamento departamento);
    }

    public DepartamentoAdapter(List<Departamento> departamentos, OnDepartamentoClickListener listener) {
        this.departamentos = departamentos;
        this.listener = listener;
    }

    @NonNull
    @Override
    public DepartamentoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_departamentos, parent, false);
        return new DepartamentoViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull DepartamentoViewHolder holder, int position) {
        Departamento departamento = departamentos.get(position);
        holder.bind(departamento, listener);
    }

    @Override
    public int getItemCount() {
        return departamentos.size();
    }

    public void updateList(List<Departamento> newDepartamentos) {
        departamentos = newDepartamentos;
        notifyDataSetChanged();
    }

    static class DepartamentoViewHolder extends RecyclerView.ViewHolder {
        TextView txtCodigoItemDep, txtDescripcionItemDep, txtEstadoItemDep;

        public DepartamentoViewHolder(@NonNull View itemView) {
            super(itemView);
            txtCodigoItemDep = itemView.findViewById(R.id.txtCodigoItemDep);
            txtDescripcionItemDep = itemView.findViewById(R.id.txtDescripcionItemDep);
            txtEstadoItemDep = itemView.findViewById(R.id.txtEstadoItemDep);
        }

        public void bind(Departamento departamento, OnDepartamentoClickListener listener) {
            txtCodigoItemDep.setText(departamento.getCodigo());
            txtDescripcionItemDep.setText(departamento.getNombre());

            // Configurar estado
            String estado = departamento.getEstadoRegistro();
            if ("A".equals(estado)) {
                txtEstadoItemDep.setText("Activo");
                txtEstadoItemDep.setBackgroundColor(itemView.getContext().getColor(R.color.gold));
            } else if ("I".equals(estado)) {
                txtEstadoItemDep.setText("Inactivo");
                txtEstadoItemDep.setBackgroundColor(itemView.getContext().getColor(R.color.gray));
            } else {
                txtEstadoItemDep.setText("Eliminado");
                txtEstadoItemDep.setBackgroundColor(itemView.getContext().getColor(R.color.red));
            }

            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onDepartamentoClick(departamento);
                }
            });
        }
    }
}