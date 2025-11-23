// modules/publicidad/dialog/SeleccionarDepartamentoDialog.java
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
import com.example.appgestion.modules.departamentos.adapter.DepartamentoDialogAdapter;
import com.example.appgestion.modules.departamentos.model.Departamento;
import com.google.firebase.database.*;
import java.util.ArrayList;
import java.util.List;

public class SeleccionarDepartamentoDialog extends DialogFragment {
    private RecyclerView rvDialogDepartamentos;
    private EditText edtBuscarDialogDepartamento;
    private DepartamentoDialogAdapter adapter;
    private List<Departamento> departamentosList;
    private List<Departamento> departamentosFiltrados;
    private DatabaseReference departamentosRef;
    private OnDepartamentoSeleccionadoListener listener;
    private Departamento departamentoSeleccionado;

    public interface OnDepartamentoSeleccionadoListener {
        void onDepartamentoSeleccionado(Departamento departamento);
    }

    public void setOnDepartamentoSeleccionadoListener(OnDepartamentoSeleccionadoListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
        LayoutInflater inflater = requireActivity().getLayoutInflater();
        View view = inflater.inflate(R.layout.dialog_seleccionar_departamento, null);

        // Inicializar Firebase
        departamentosRef = FirebaseDatabase.getInstance().getReference("departamentos");

        // Inicializar listas
        departamentosList = new ArrayList<>();
        departamentosFiltrados = new ArrayList<>();

        // Inicializar vistas
        rvDialogDepartamentos = view.findViewById(R.id.rvDialogDepartamentos);
        edtBuscarDialogDepartamento = view.findViewById(R.id.edtBuscarDialogDepartamento);

        // Configurar RecyclerView
        adapter = new DepartamentoDialogAdapter(departamentosFiltrados, this::onDepartamentoClick);
        rvDialogDepartamentos.setLayoutManager(new LinearLayoutManager(getContext()));
        rvDialogDepartamentos.setAdapter(adapter);

        // Cargar departamentos
        cargarDepartamentos();

        // Configurar buscador
        configurarBuscador();

        // Configurar botones
        view.findViewById(R.id.btnCerrarDialogDepartamento).setOnClickListener(v -> dismiss());
        view.findViewById(R.id.btnCancelarDialogDepartamento).setOnClickListener(v -> dismiss());
        view.findViewById(R.id.btnSeleccionarDialogDepartamento).setOnClickListener(v -> seleccionarDepartamento());

        builder.setView(view);
        return builder.create();
    }

    private void cargarDepartamentos() {
        departamentosRef.orderByChild("nombre").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                departamentosList.clear();
                for (DataSnapshot dataSnapshot : snapshot.getChildren()) {
                    Departamento departamento = dataSnapshot.getValue(Departamento.class);
                    if (departamento != null && "A".equals(departamento.getEstadoRegistro())) {
                        departamentosList.add(departamento);
                    }
                }
                departamentosFiltrados.clear();
                departamentosFiltrados.addAll(departamentosList);
                adapter.updateList(departamentosFiltrados);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(getContext(), "Error al cargar departamentos", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void configurarBuscador() {
        edtBuscarDialogDepartamento.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filtrarDepartamentos(s.toString());
            }

            @Override
            public void afterTextChanged(android.text.Editable s) {}
        });
    }

    private void filtrarDepartamentos(String texto) {
        departamentosFiltrados.clear();
        if (texto.isEmpty()) {
            departamentosFiltrados.addAll(departamentosList);
        } else {
            for (Departamento departamento : departamentosList) {
                if (departamento.getNombre().toLowerCase().contains(texto.toLowerCase()) ||
                        departamento.getCodigo().toLowerCase().contains(texto.toLowerCase())) {
                    departamentosFiltrados.add(departamento);
                }
            }
        }
        adapter.updateList(departamentosFiltrados);
    }

    private void onDepartamentoClick(Departamento departamento) {
        departamentoSeleccionado = departamento;
        // Aquí puedes resaltar visualmente el item seleccionado si lo deseas
    }

    private void seleccionarDepartamento() {
        if (departamentoSeleccionado != null) {
            if (listener != null) {
                listener.onDepartamentoSeleccionado(departamentoSeleccionado);
            }
            dismiss();
        } else {
            Toast.makeText(getContext(), "Seleccione un departamento", Toast.LENGTH_SHORT).show();
        }
    }
}