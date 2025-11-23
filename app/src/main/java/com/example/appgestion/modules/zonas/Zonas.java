// modules/zonas/Zonas.java
package com.example.appgestion.modules.zonas;

import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.appgestion.R;
import com.example.appgestion.modules.zonas.adapter.ZonaAdapter;
import com.example.appgestion.modules.zonas.dialog.RegistroZonaDialog;
import com.example.appgestion.modules.zonas.model.Zona;
import com.google.firebase.database.*;
import java.util.ArrayList;
import java.util.List;

public class Zonas extends AppCompatActivity implements
        ZonaAdapter.OnZonaClickListener,
        RegistroZonaDialog.OnZonaGuardadoListener {

    private RecyclerView rvZonas;
    private EditText edtBuscarZona, edtCodigoZona, edtNombreZona;
    private TextView tvEstadoBadgeZona;
    private Button btnAgregarZona, btnModificarZona, btnEliminarZona,
            btnInactivarZona, btnReactivarZona, btnGuardarZona, btnCancelarZona, btnSalirZona;

    // Agregar estas vistas para controlar la visibilidad
    private LinearLayout filaModificarEliminar, filaInactivarReactivar, filaGuardarCancelar;

    private ZonaAdapter adapter;
    private List<Zona> zonasList;
    private List<Zona> zonasFiltradas;
    private DatabaseReference zonasRef;
    private Zona zonaSeleccionada;
    private String nombreOriginal;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_zonas);

        // Inicializar Firebase
        zonasRef = FirebaseDatabase.getInstance().getReference("zonas");

        // Inicializar listas
        zonasList = new ArrayList<>();
        zonasFiltradas = new ArrayList<>();

        // Inicializar vistas
        initViews();
        configurarRecyclerView();
        configurarEventos();
        cargarZonas();

        // Estado inicial
        modoVisualizacion();
    }

    private void initViews() {
        rvZonas = findViewById(R.id.rvZonas);
        edtBuscarZona = findViewById(R.id.edtBuscarZona);
        edtCodigoZona = findViewById(R.id.edtCodigoZona);
        edtNombreZona = findViewById(R.id.edtNombreZona);
        tvEstadoBadgeZona = findViewById(R.id.tvEstadoBadgeZona);

        btnAgregarZona = findViewById(R.id.btnAgregarZona);
        btnModificarZona = findViewById(R.id.btnModificarZona);
        btnEliminarZona = findViewById(R.id.btnEliminarZona);
        btnInactivarZona = findViewById(R.id.btnInactivarZona);
        btnReactivarZona = findViewById(R.id.btnReactivarZona);
        btnGuardarZona = findViewById(R.id.btnGuardarZona);
        btnCancelarZona = findViewById(R.id.btnCancelarZona);
        btnSalirZona = findViewById(R.id.btnSalirZona);

        // Inicializar los LinearLayouts (debes agregar estos IDs en tu layout)
        filaModificarEliminar = findViewById(R.id.filaModificarEliminar);
        filaInactivarReactivar = findViewById(R.id.filaInactivarReactivar);
        filaGuardarCancelar = findViewById(R.id.filaGuardarCancelar);
    }

    private void configurarRecyclerView() {
        adapter = new ZonaAdapter(zonasFiltradas, this);
        rvZonas.setLayoutManager(new LinearLayoutManager(this));
        rvZonas.setAdapter(adapter);
    }

    private void configurarEventos() {
        btnAgregarZona.setOnClickListener(v -> mostrarDialogRegistro());
        btnSalirZona.setOnClickListener(v -> finish());

        btnModificarZona.setOnClickListener(v -> modoEdicion());
        btnCancelarZona.setOnClickListener(v -> cancelarEdicion());
        btnGuardarZona.setOnClickListener(v -> guardarCambios());

        btnEliminarZona.setOnClickListener(v -> eliminarZona());
        btnInactivarZona.setOnClickListener(v -> inactivarZona());
        btnReactivarZona.setOnClickListener(v -> reactivarZona());

        // Configurar buscador
        edtBuscarZona.addTextChangedListener(new android.text.TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                filtrarZonas(s.toString());
            }
            @Override public void afterTextChanged(android.text.Editable s) {}
        });
    }

    private void cargarZonas() {
        zonasRef.orderByChild("nombre").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                zonasList.clear();
                for (DataSnapshot dataSnapshot : snapshot.getChildren()) {
                    Zona zona = dataSnapshot.getValue(Zona.class);
                    if (zona != null && !"*".equals(zona.getEstadoRegistro())) {
                        zonasList.add(zona);
                    }
                }
                filtrarZonas(edtBuscarZona.getText().toString());
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(Zonas.this, "Error al cargar zonas", Toast.LENGTH_SHORT).show();
            }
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

    private void mostrarDialogRegistro() {
        RegistroZonaDialog dialog = new RegistroZonaDialog();
        dialog.show(getSupportFragmentManager(), "RegistroZonaDialog");
    }

    @Override
    public void onZonaClick(Zona zona) {
        zonaSeleccionada = zona;
        mostrarDetallesZona(zona);
        actualizarEstadoBotones();
    }

    private void mostrarDetallesZona(Zona zona) {
        edtCodigoZona.setText(zona.getCodigo());
        edtNombreZona.setText(zona.getNombre());

        String estado = zona.getEstadoRegistro();
        if ("A".equals(estado)) {
            tvEstadoBadgeZona.setText("Activo");
            tvEstadoBadgeZona.setBackgroundColor(getColor(R.color.gold));
        } else if ("I".equals(estado)) {
            tvEstadoBadgeZona.setText("Inactivo");
            tvEstadoBadgeZona.setBackgroundColor(getColor(R.color.gray));
        }

        // Guardar el nombre original
        nombreOriginal = zona.getNombre();

        // Siempre en modo visualización al mostrar detalles
        modoVisualizacion();
    }

    // MODO VISUALIZACIÓN: Campos inhabilitados, solo botones Modificar/Eliminar visibles
    private void modoVisualizacion() {
        // Campos inhabilitados
        edtNombreZona.setEnabled(false);
        edtCodigoZona.setEnabled(false);

        // Mostrar solo Modificar/Eliminar
        filaModificarEliminar.setVisibility(View.VISIBLE);
        filaInactivarReactivar.setVisibility(View.GONE);
        filaGuardarCancelar.setVisibility(View.GONE);

        // Si hay zona seleccionada, actualizar estado de botones
        if (zonaSeleccionada != null) {
            actualizarEstadoBotones();
        }
    }

    // MODO EDICIÓN: Campos habilitados, botones de acción visibles
    private void modoEdicion() {
        if (zonaSeleccionada != null) {
            // Guardar el valor actual antes de editar (por si cancela)
            nombreOriginal = edtNombreZona.getText().toString();

            // Campos habilitados (excepto código)
            edtNombreZona.setEnabled(true);
            edtCodigoZona.setEnabled(false); // El código nunca se puede editar

            // Ocultar Modificar/Eliminar, mostrar los demás botones
            filaModificarEliminar.setVisibility(View.GONE);
            filaInactivarReactivar.setVisibility(View.VISIBLE);
            filaGuardarCancelar.setVisibility(View.VISIBLE);

            // Actualizar estado de botones Inactivar/Reactivar
            actualizarEstadoBotonesEdicion();
        }
    }

    private void guardarCambios() {
        if (zonaSeleccionada != null) {
            String nuevoNombre = edtNombreZona.getText().toString().trim();

            if (nuevoNombre.isEmpty()) {
                edtNombreZona.setError("Ingrese el nombre de la zona");
                return;
            }

            zonaSeleccionada.setNombre(nuevoNombre);

            zonasRef.child(zonaSeleccionada.getCodigo()).setValue(zonaSeleccionada)
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(this, "Zona actualizada", Toast.LENGTH_SHORT).show();
                        // Actualizar el nombre original con el nuevo valor guardado
                        nombreOriginal = nuevoNombre;
                        modoVisualizacion();
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(this, "Error al actualizar", Toast.LENGTH_SHORT).show();
                    });
        }
    }

    private void cancelarEdicion() {
        if (zonaSeleccionada != null) {
            // Restaurar el valor original
            edtNombreZona.setText(nombreOriginal);

            // Si la zona tenía cambios no guardados, restaurar también el objeto
            if (zonaSeleccionada != null) {
                zonaSeleccionada.setNombre(nombreOriginal);
            }

            Toast.makeText(this, "Cambios cancelados", Toast.LENGTH_SHORT).show();
        }

        // Volver al modo visualización
        modoVisualizacion();
    }

    private void eliminarZona() {
        if (zonaSeleccionada != null) {
            new AlertDialog.Builder(this)
                    .setTitle("Confirmar Eliminación")
                    .setMessage("¿Está seguro de eliminar la zona " + zonaSeleccionada.getNombre() + "?")
                    .setPositiveButton("Eliminar", (dialog, which) -> {
                        zonaSeleccionada.setEstadoRegistro("*");
                        zonasRef.child(zonaSeleccionada.getCodigo()).setValue(zonaSeleccionada)
                                .addOnSuccessListener(aVoid -> {
                                    Toast.makeText(this, "Zona eliminada", Toast.LENGTH_SHORT).show();
                                    limpiarDetalles();
                                });
                    })
                    .setNegativeButton("Cancelar", null)
                    .show();
        }
    }

    private void inactivarZona() {
        if (zonaSeleccionada != null && "A".equals(zonaSeleccionada.getEstadoRegistro())) {
            zonaSeleccionada.setEstadoRegistro("I");
            zonasRef.child(zonaSeleccionada.getCodigo()).setValue(zonaSeleccionada)
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(this, "Zona inactivada", Toast.LENGTH_SHORT).show();
                        mostrarDetallesZona(zonaSeleccionada);
                    });
        }
    }

    private void reactivarZona() {
        if (zonaSeleccionada != null && "I".equals(zonaSeleccionada.getEstadoRegistro())) {
            zonaSeleccionada.setEstadoRegistro("A");
            zonasRef.child(zonaSeleccionada.getCodigo()).setValue(zonaSeleccionada)
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(this, "Zona reactivada", Toast.LENGTH_SHORT).show();
                        mostrarDetallesZona(zonaSeleccionada);
                    });
        }
    }

    private void actualizarEstadoBotones() {
        boolean tieneSeleccion = zonaSeleccionada != null;
        btnModificarZona.setEnabled(tieneSeleccion);
        btnEliminarZona.setEnabled(tieneSeleccion);
    }

    private void actualizarEstadoBotonesEdicion() {
        if (zonaSeleccionada != null) {
            btnInactivarZona.setEnabled("A".equals(zonaSeleccionada.getEstadoRegistro()));
            btnReactivarZona.setEnabled("I".equals(zonaSeleccionada.getEstadoRegistro()));
        }
    }

    private void limpiarDetalles() {
        edtCodigoZona.setText("");
        edtNombreZona.setText("");
        tvEstadoBadgeZona.setText("Activo");
        tvEstadoBadgeZona.setBackgroundColor(getColor(R.color.gold));
        zonaSeleccionada = null;
        modoVisualizacion();
    }

    @Override
    public void onZonaGuardado() {
        cargarZonas(); // Recargar la lista
        Toast.makeText(this, "Zona guardada exitosamente", Toast.LENGTH_SHORT).show();
    }
}