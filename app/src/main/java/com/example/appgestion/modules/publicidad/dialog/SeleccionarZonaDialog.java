// modules/publicidad/dialog/SeleccionarZonaDialog.java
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
import com.example.appgestion.modules.zonas.adapter.ZonaDialogAdapter;
import com.example.appgestion.modules.zonas.model.Zona;
import com.google.firebase.database.*;
import java.util.ArrayList;
import java.util.List;

public class SeleccionarZonaDialog extends DialogFragment {
    private RecyclerView rvDialogZonas;
    private EditText edtBuscarDialogZona;
    private ZonaDialogAdapter adapter;
    private List<Zona> zonasList;
    private List<Zona> zonasFiltradas;
    private DatabaseReference zonasRef;
    private OnZonaSeleccionadoListener listener;
    private Zona zonaSeleccionada;

    public interface OnZonaSeleccionadoListener {
        void onZonaSeleccionado(Zona zona);
    }

    public void setOnZonaSeleccionadoListener(OnZonaSeleccionadoListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
        LayoutInflater inflater = requireActivity().getLayoutInflater();
        View view = inflater.inflate(R.layout.dialog_seleccionar_zonas, null);

        // Inicializar Firebase
        zonasRef = FirebaseDatabase.getInstance().getReference("zonas");

        // Inicializar listas
        zonasList = new ArrayList<>();
        zonasFiltradas = new ArrayList<>();

        // Inicializar vistas
        rvDialogZonas = view.findViewById(R.id.rvDialogZonas);
        edtBuscarDialogZona = view.findViewById(R.id.edtBuscarDialogZona);

        // Configurar RecyclerView
        adapter = new ZonaDialogAdapter(zonasFiltradas, this::onZonaClick);
        rvDialogZonas.setLayoutManager(new LinearLayoutManager(getContext()));
        rvDialogZonas.setAdapter(adapter);

        // Cargar zonas
        cargarZonas();

        // Configurar buscador
        configurarBuscador();

        // Configurar botones
        view.findViewById(R.id.btnCerrarDialogZona).setOnClickListener(v -> dismiss());
        view.findViewById(R.id.btnCancelarDialogZona).setOnClickListener(v -> dismiss());
        view.findViewById(R.id.btnSeleccionarDialogZona).setOnClickListener(v -> seleccionarZona());

        builder.setView(view);
        return builder.create();
    }

    private void cargarZonas() {
        zonasRef.orderByChild("nombre").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                zonasList.clear();
                for (DataSnapshot dataSnapshot : snapshot.getChildren()) {
                    Zona zona = dataSnapshot.getValue(Zona.class);
                    if (zona != null && "A".equals(zona.getEstadoRegistro())) {
                        zonasList.add(zona);
                    }
                }
                zonasFiltradas.clear();
                zonasFiltradas.addAll(zonasList);
                adapter.updateList(zonasFiltradas);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(getContext(), "Error al cargar zonas", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void configurarBuscador() {
        edtBuscarDialogZona.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filtrarZonas(s.toString());
            }

            @Override
            public void afterTextChanged(android.text.Editable s) {}
        });
    }

    private void filtrarZonas(String texto) {
        zonasFiltradas.clear();
        if (texto.isEmpty()) {
            zonasFiltradas.addAll(zonasList);
        } else {
            for (Zona zona : zonasList) {
                if (zona.getNombre().toLowerCase().contains(texto.toLowerCase()) ||
                        zona.getCodigo().toLowerCase().contains(texto.toLowerCase())) {
                    zonasFiltradas.add(zona);
                }
            }
        }
        adapter.updateList(zonasFiltradas);
    }

    private void onZonaClick(Zona zona) {
        zonaSeleccionada = zona;
        // Aquí puedes resaltar visualmente el item seleccionado si lo deseas
    }

    private void seleccionarZona() {
        if (zonaSeleccionada != null) {
            if (listener != null) {
                listener.onZonaSeleccionado(zonaSeleccionada);
            }
            dismiss();
        } else {
            Toast.makeText(getContext(), "Seleccione una zona", Toast.LENGTH_SHORT).show();
        }
    }
}