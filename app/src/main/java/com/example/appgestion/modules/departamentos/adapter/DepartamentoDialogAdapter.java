// modules/departamentos/adapter/DepartamentoDialogAdapter.java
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

public class DepartamentoDialogAdapter extends RecyclerView.Adapter<DepartamentoDialogAdapter.DepartamentoDialogViewHolder> {
    private List<Departamento> departamentos;
    private OnDepartamentoDialogClickListener listener;

    public interface OnDepartamentoDialogClickListener {
        void onDepartamentoDialogClick(Departamento departamento);
    }

    public DepartamentoDialogAdapter(List<Departamento> departamentos, OnDepartamentoDialogClickListener listener) {
        this.departamentos = departamentos;
        this.listener = listener;
    }

    @NonNull
    @Override
    public DepartamentoDialogViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_dialog_departamento, parent, false);
        return new DepartamentoDialogViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull DepartamentoDialogViewHolder holder, int position) {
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

    static class DepartamentoDialogViewHolder extends RecyclerView.ViewHolder {
        TextView txtCodigoDepartamentoItem, txtNombreDepartamentoItem;

        public DepartamentoDialogViewHolder(@NonNull View itemView) {
            super(itemView);
            txtCodigoDepartamentoItem = itemView.findViewById(R.id.txtCodigoDepartamentoItem);
            txtNombreDepartamentoItem = itemView.findViewById(R.id.txtNombreDepartamentoItem);
        }

        public void bind(Departamento departamento, OnDepartamentoDialogClickListener listener) {
            txtCodigoDepartamentoItem.setText(departamento.getCodigo());
            txtNombreDepartamentoItem.setText(departamento.getNombre());

            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onDepartamentoDialogClick(departamento);
                }
            });
        }
    }
}