// modules/clientes/adapter/ClienteDialogAdapter.java
package com.example.appgestion.modules.clientes.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.appgestion.R;
import com.example.appgestion.modules.clientes.model.Cliente;
import java.util.List;

public class ClienteDialogAdapter extends RecyclerView.Adapter<ClienteDialogAdapter.ClienteDialogViewHolder> {
    private List<Cliente> clientes;
    private OnClienteDialogClickListener listener;

    public interface OnClienteDialogClickListener {
        void onClienteDialogClick(Cliente cliente);
    }

    public ClienteDialogAdapter(List<Cliente> clientes, OnClienteDialogClickListener listener) {
        this.clientes = clientes;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ClienteDialogViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_dialog_cliente, parent, false);
        return new ClienteDialogViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ClienteDialogViewHolder holder, int position) {
        Cliente cliente = clientes.get(position);
        holder.bind(cliente, listener);
    }

    @Override
    public int getItemCount() {
        return clientes.size();
    }

    public void updateList(List<Cliente> newClientes) {
        clientes = newClientes;
        notifyDataSetChanged();
    }

    static class ClienteDialogViewHolder extends RecyclerView.ViewHolder {
        TextView txtCodigoClienteItem, txtNombreClienteItem;

        public ClienteDialogViewHolder(@NonNull View itemView) {
            super(itemView);
            txtCodigoClienteItem = itemView.findViewById(R.id.txtCodigoClienteItem);
            txtNombreClienteItem = itemView.findViewById(R.id.txtNombreClienteItem);
        }

        public void bind(Cliente cliente, OnClienteDialogClickListener listener) {
            txtCodigoClienteItem.setText(cliente.getCodigo());
            txtNombreClienteItem.setText(cliente.getNombre());

            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onClienteDialogClick(cliente);
                }
            });
        }
    }
}