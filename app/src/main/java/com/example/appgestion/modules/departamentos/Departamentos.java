// modules/departamentos/Departamentos.java
package com.example.appgestion.modules.departamentos;

import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.appgestion.R;
import com.example.appgestion.modules.departamentos.adapter.DepartamentoAdapter;
import com.example.appgestion.modules.departamentos.dialog.RegistroDepartamentoDialog;
import com.example.appgestion.modules.departamentos.model.Departamento;
import com.google.firebase.database.*;
import java.util.ArrayList;
import java.util.List;

public class Departamentos extends AppCompatActivity implements
        DepartamentoAdapter.OnDepartamentoClickListener,
        RegistroDepartamentoDialog.OnDepartamentoGuardadoListener {

    private RecyclerView rvDepartamentosDep;
    private EditText edtBuscarDep, edtCodigoDep, edtNombreDep;
    private TextView tvEstadoBadgeDep;
    private Button btnAgregarDep, btnModificarDep, btnEliminarDep,
            btnInactivarDep, btnReactivarDep, btnGuardarDep, btnCancelarDep, btnSalirDep;

    // Agregar estas vistas para controlar la visibilidad
    private LinearLayout filaModificarEliminar, filaInactivarReactivar, filaGuardarCancelar;

    private DepartamentoAdapter adapter;
    private List<Departamento> departamentosList;
    private List<Departamento> departamentosFiltrados;
    private DatabaseReference departamentosRef;
    private Departamento departamentoSeleccionado;
    private String nombreOriginal;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_departamentos);

        // Inicializar Firebase
        departamentosRef = FirebaseDatabase.getInstance().getReference("departamentos");

        // Inicializar listas
        departamentosList = new ArrayList<>();
        departamentosFiltrados = new ArrayList<>();

        // Inicializar vistas
        initViews();
        configurarRecyclerView();
        configurarEventos();
        cargarDepartamentos();

        // Estado inicial
        modoVisualizacion();
    }

    private void initViews() {
        rvDepartamentosDep = findViewById(R.id.rvDepartamentosDep);
        edtBuscarDep = findViewById(R.id.edtBuscarDep);
        edtCodigoDep = findViewById(R.id.edtCodigoDep);
        edtNombreDep = findViewById(R.id.edtNombreDep);
        tvEstadoBadgeDep = findViewById(R.id.tvEstadoBadgeDep);

        btnAgregarDep = findViewById(R.id.btnAgregarDep);
        btnModificarDep = findViewById(R.id.btnModificarDep);
        btnEliminarDep = findViewById(R.id.btnEliminarDep);
        btnInactivarDep = findViewById(R.id.btnInactivarDep);
        btnReactivarDep = findViewById(R.id.btnReactivarDep);
        btnGuardarDep = findViewById(R.id.btnGuardarDep);
        btnCancelarDep = findViewById(R.id.btnCancelarDep);
        btnSalirDep = findViewById(R.id.btnSalirDep);

        // Inicializar los LinearLayouts (debes agregar estos IDs en tu layout)
        filaModificarEliminar = findViewById(R.id.filaModificarEliminar);
        filaInactivarReactivar = findViewById(R.id.filaInactivarReactivar);
        filaGuardarCancelar = findViewById(R.id.filaGuardarCancelar);
    }

    private void configurarRecyclerView() {
        adapter = new DepartamentoAdapter(departamentosFiltrados, this);
        rvDepartamentosDep.setLayoutManager(new LinearLayoutManager(this));
        rvDepartamentosDep.setAdapter(adapter);
    }

    private void configurarEventos() {
        btnAgregarDep.setOnClickListener(v -> mostrarDialogRegistro());
        btnSalirDep.setOnClickListener(v -> finish());

        btnModificarDep.setOnClickListener(v -> modoEdicion());
        btnCancelarDep.setOnClickListener(v -> cancelarEdicion());
        btnGuardarDep.setOnClickListener(v -> guardarCambios());

        btnEliminarDep.setOnClickListener(v -> eliminarDepartamento());
        btnInactivarDep.setOnClickListener(v -> inactivarDepartamento());
        btnReactivarDep.setOnClickListener(v -> reactivarDepartamento());

        // Configurar buscador
        edtBuscarDep.addTextChangedListener(new android.text.TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                filtrarDepartamentos(s.toString());
            }
            @Override public void afterTextChanged(android.text.Editable s) {}
        });
    }

    private void cargarDepartamentos() {
        departamentosRef.orderByChild("nombre").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                departamentosList.clear();
                for (DataSnapshot dataSnapshot : snapshot.getChildren()) {
                    Departamento departamento = dataSnapshot.getValue(Departamento.class);
                    if (departamento != null && !"*".equals(departamento.getEstadoRegistro())) {
                        departamentosList.add(departamento);
                    }
                }
                filtrarDepartamentos(edtBuscarDep.getText().toString());
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(Departamentos.this, "Error al cargar departamentos", Toast.LENGTH_SHORT).show();
            }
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

    private void mostrarDialogRegistro() {
        RegistroDepartamentoDialog dialog = new RegistroDepartamentoDialog();
        dialog.show(getSupportFragmentManager(), "RegistroDepartamentoDialog");
    }

    @Override
    public void onDepartamentoClick(Departamento departamento) {
        departamentoSeleccionado = departamento;
        mostrarDetallesDepartamento(departamento);
        actualizarEstadoBotones();
    }

    private void mostrarDetallesDepartamento(Departamento departamento) {
        edtCodigoDep.setText(departamento.getCodigo());
        edtNombreDep.setText(departamento.getNombre());

        String estado = departamento.getEstadoRegistro();
        if ("A".equals(estado)) {
            tvEstadoBadgeDep.setText("Activo");
            tvEstadoBadgeDep.setBackgroundColor(getColor(R.color.gold));
        } else if ("I".equals(estado)) {
            tvEstadoBadgeDep.setText("Inactivo");
            tvEstadoBadgeDep.setBackgroundColor(getColor(R.color.gray));
        }

        // Guardar el nombre original
        nombreOriginal = departamento.getNombre();

        // Siempre en modo visualización al mostrar detalles
        modoVisualizacion();
    }

    // MODO VISUALIZACIÓN: Campos inhabilitados, solo botones Modificar/Eliminar visibles
    private void modoVisualizacion() {
        // Campos inhabilitados
        edtNombreDep.setEnabled(false);
        edtCodigoDep.setEnabled(false);

        // Mostrar solo Modificar/Eliminar
        filaModificarEliminar.setVisibility(View.VISIBLE);
        filaInactivarReactivar.setVisibility(View.GONE);
        filaGuardarCancelar.setVisibility(View.GONE);

        // Si hay departamento seleccionado, actualizar estado de botones
        if (departamentoSeleccionado != null) {
            actualizarEstadoBotones();
        }
    }

    // MODO EDICIÓN: Campos habilitados, botones de acción visibles
    private void modoEdicion() {
        if (departamentoSeleccionado != null) {
            // Guardar el valor actual antes de editar (por si cancela)
            nombreOriginal = edtNombreDep.getText().toString();

            // Campos habilitados (excepto código)
            edtNombreDep.setEnabled(true);
            edtCodigoDep.setEnabled(false); // El código nunca se puede editar

            // Ocultar Modificar/Eliminar, mostrar los demás botones
            filaModificarEliminar.setVisibility(View.GONE);
            filaInactivarReactivar.setVisibility(View.VISIBLE);
            filaGuardarCancelar.setVisibility(View.VISIBLE);

            // Actualizar estado de botones Inactivar/Reactivar
            actualizarEstadoBotonesEdicion();
        }
    }

    private void guardarCambios() {
        if (departamentoSeleccionado != null) {
            String nuevoNombre = edtNombreDep.getText().toString().trim();

            if (nuevoNombre.isEmpty()) {
                edtNombreDep.setError("Ingrese el nombre del departamento");
                return;
            }

            departamentoSeleccionado.setNombre(nuevoNombre);

            departamentosRef.child(departamentoSeleccionado.getCodigo()).setValue(departamentoSeleccionado)
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(this, "Departamento actualizado", Toast.LENGTH_SHORT).show();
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
        if (departamentoSeleccionado != null) {
            // Restaurar el valor original
            edtNombreDep.setText(nombreOriginal);

            // Si el departamento tenía cambios no guardados, restaurar también el objeto
            if (departamentoSeleccionado != null) {
                departamentoSeleccionado.setNombre(nombreOriginal);
            }

            Toast.makeText(this, "Cambios cancelados", Toast.LENGTH_SHORT).show();
        }

        // Volver al modo visualización
        modoVisualizacion();
    }

    private void eliminarDepartamento() {
        if (departamentoSeleccionado != null) {
            new AlertDialog.Builder(this)
                    .setTitle("Confirmar Eliminación")
                    .setMessage("¿Está seguro de eliminar el departamento " + departamentoSeleccionado.getNombre() + "?")
                    .setPositiveButton("Eliminar", (dialog, which) -> {
                        departamentoSeleccionado.setEstadoRegistro("*");
                        departamentosRef.child(departamentoSeleccionado.getCodigo()).setValue(departamentoSeleccionado)
                                .addOnSuccessListener(aVoid -> {
                                    Toast.makeText(this, "Departamento eliminado", Toast.LENGTH_SHORT).show();
                                    limpiarDetalles();
                                });
                    })
                    .setNegativeButton("Cancelar", null)
                    .show();
        }
    }

    private void inactivarDepartamento() {
        if (departamentoSeleccionado != null && "A".equals(departamentoSeleccionado.getEstadoRegistro())) {
            departamentoSeleccionado.setEstadoRegistro("I");
            departamentosRef.child(departamentoSeleccionado.getCodigo()).setValue(departamentoSeleccionado)
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(this, "Departamento inactivado", Toast.LENGTH_SHORT).show();
                        mostrarDetallesDepartamento(departamentoSeleccionado);
                    });
        }
    }

    private void reactivarDepartamento() {
        if (departamentoSeleccionado != null && "I".equals(departamentoSeleccionado.getEstadoRegistro())) {
            departamentoSeleccionado.setEstadoRegistro("A");
            departamentosRef.child(departamentoSeleccionado.getCodigo()).setValue(departamentoSeleccionado)
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(this, "Departamento reactivado", Toast.LENGTH_SHORT).show();
                        mostrarDetallesDepartamento(departamentoSeleccionado);
                    });
        }
    }

    private void actualizarEstadoBotones() {
        boolean tieneSeleccion = departamentoSeleccionado != null;
        btnModificarDep.setEnabled(tieneSeleccion);
        btnEliminarDep.setEnabled(tieneSeleccion);
    }

    private void actualizarEstadoBotonesEdicion() {
        if (departamentoSeleccionado != null) {
            btnInactivarDep.setEnabled("A".equals(departamentoSeleccionado.getEstadoRegistro()));
            btnReactivarDep.setEnabled("I".equals(departamentoSeleccionado.getEstadoRegistro()));
        }
    }

    private void limpiarDetalles() {
        edtCodigoDep.setText("");
        edtNombreDep.setText("");
        tvEstadoBadgeDep.setText("Activo");
        tvEstadoBadgeDep.setBackgroundColor(getColor(R.color.gold));
        departamentoSeleccionado = null;
        modoVisualizacion();
    }

    @Override
    public void onDepartamentoGuardado() {
        cargarDepartamentos(); // Recargar la lista
        Toast.makeText(this, "Departamento guardado exitosamente", Toast.LENGTH_SHORT).show();
    }
}