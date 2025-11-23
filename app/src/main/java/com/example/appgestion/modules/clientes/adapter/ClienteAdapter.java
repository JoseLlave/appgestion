// modules/clientes/adapter/ClienteAdapter.java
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

public class ClienteAdapter extends RecyclerView.Adapter<ClienteAdapter.ClienteViewHolder> {
    private List<Cliente> clientes;
    private OnClienteClickListener listener;

    public interface OnClienteClickListener {
        void onClienteClick(Cliente cliente);
    }

    public ClienteAdapter(List<Cliente> clientes, OnClienteClickListener listener) {
        this.clientes = clientes;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ClienteViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_clientes, parent, false);
        return new ClienteViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ClienteViewHolder holder, int position) {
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

    static class ClienteViewHolder extends RecyclerView.ViewHolder {
        TextView txtCodigoItemCli, txtDescripcionItemCli, txtEstadoItemCli;

        public ClienteViewHolder(@NonNull View itemView) {
            super(itemView);
            txtCodigoItemCli = itemView.findViewById(R.id.txtCodigoItemCli);
            txtDescripcionItemCli = itemView.findViewById(R.id.txtDescripcionItemCli);
            txtEstadoItemCli = itemView.findViewById(R.id.txtEstadoItemCli);
        }

        public void bind(Cliente cliente, OnClienteClickListener listener) {
            txtCodigoItemCli.setText(cliente.getCodigo());
            txtDescripcionItemCli.setText(cliente.getNombre());

            // Configurar estado
            String estado = cliente.getEstadoRegistro();
            if ("A".equals(estado)) {
                txtEstadoItemCli.setText("Activo");
                txtEstadoItemCli.setBackgroundColor(itemView.getContext().getColor(R.color.gold));
            } else if ("I".equals(estado)) {
                txtEstadoItemCli.setText("Inactivo");
                txtEstadoItemCli.setBackgroundColor(itemView.getContext().getColor(R.color.gray));
            } else {
                txtEstadoItemCli.setText("Eliminado");
                txtEstadoItemCli.setBackgroundColor(itemView.getContext().getColor(R.color.red));
            }

            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onClienteClick(cliente);
                }
            });
        }
    }
}