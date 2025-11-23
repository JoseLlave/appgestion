// modules/publicidad/dialog/SeleccionarClienteDialog.java
package com.example.appgestion.modules.publicidad.dialog;

import android.app.AlertDialog;
import android.app.Dialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.appgestion.R;
import com.example.appgestion.modules.clientes.adapter.ClienteDialogAdapter;
import com.example.appgestion.modules.clientes.model.Cliente;
import com.google.firebase.database.*;
import java.util.ArrayList;
import java.util.List;

public class SeleccionarClienteDialog extends DialogFragment {
    private RecyclerView rvDialogClientes;
    private EditText edtBuscarDialogCliente;
    private ClienteDialogAdapter adapter;
    private List<Cliente> clientesList;
    private List<Cliente> clientesFiltrados;
    private DatabaseReference clientesRef;
    private OnClienteSeleccionadoListener listener;
    private Cliente clienteSeleccionado;

    public interface OnClienteSeleccionadoListener {
        void onClienteSeleccionado(Cliente cliente);
    }

    public void setOnClienteSeleccionadoListener(OnClienteSeleccionadoListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
        LayoutInflater inflater = requireActivity().getLayoutInflater();
        View view = inflater.inflate(R.layout.dialog_seleccionar_cliente, null);

        // Inicializar Firebase
        clientesRef = FirebaseDatabase.getInstance().getReference("clientes");

        // Inicializar listas
        clientesList = new ArrayList<>();
        clientesFiltrados = new ArrayList<>();

        // Inicializar vistas
        rvDialogClientes = view.findViewById(R.id.rvDialogClientes);
        edtBuscarDialogCliente = view.findViewById(R.id.edtBuscarDialogCliente);

        // Configurar RecyclerView
        adapter = new ClienteDialogAdapter(clientesFiltrados, this::onClienteClick);
        rvDialogClientes.setLayoutManager(new LinearLayoutManager(getContext()));
        rvDialogClientes.setAdapter(adapter);

        // Cargar clientes
        cargarClientes();

        // Configurar buscador
        configurarBuscador();

        // Configurar botones
        view.findViewById(R.id.btnCerrarDialogCliente).setOnClickListener(v -> dismiss());
        view.findViewById(R.id.btnCancelarDialogCliente).setOnClickListener(v -> dismiss());
        view.findViewById(R.id.btnSeleccionarDialogCliente).setOnClickListener(v -> seleccionarCliente());

        builder.setView(view);
        return builder.create();
    }

    private void cargarClientes() {
        clientesRef.orderByChild("nombre").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                clientesList.clear();
                for (DataSnapshot dataSnapshot : snapshot.getChildren()) {
                    Cliente cliente = dataSnapshot.getValue(Cliente.class);
                    if (cliente != null && "A".equals(cliente.getEstadoRegistro())) {
                        clientesList.add(cliente);
                    }
                }
                clientesFiltrados.clear();
                clientesFiltrados.addAll(clientesList);
                adapter.updateList(clientesFiltrados);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(getContext(), "Error al cargar clientes", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void configurarBuscador() {
        edtBuscarDialogCliente.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filtrarClientes(s.toString());
            }

            @Override
            public void afterTextChanged(android.text.Editable s) {}
        });
    }

    private void filtrarClientes(String texto) {
        clientesFiltrados.clear();
        if (texto.isEmpty()) {
            clientesFiltrados.addAll(clientesList);
        } else {
            for (Cliente cliente : clientesList) {
                if (cliente.getNombre().toLowerCase().contains(texto.toLowerCase()) ||
                        cliente.getCodigo().toLowerCase().contains(texto.toLowerCase())) {
                    clientesFiltrados.add(cliente);
                }
            }
        }
        adapter.updateList(clientesFiltrados);
    }

    private void onClienteClick(Cliente cliente) {
        clienteSeleccionado = cliente;
        // Aquí puedes resaltar visualmente el item seleccionado si lo deseas
    }

    private void seleccionarCliente() {
        if (clienteSeleccionado != null) {
            if (listener != null) {
                listener.onClienteSeleccionado(clienteSeleccionado);
            }
            dismiss();
        } else {
            Toast.makeText(getContext(), "Seleccione un cliente", Toast.LENGTH_SHORT).show();
        }
    }
}