// modules/publicidad/Publicidad.java
package com.example.appgestion.modules.publicidad;

import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.appgestion.R;
import com.example.appgestion.modules.publicidad.adapter.PublicidadAdapter;
import com.example.appgestion.modules.publicidad.dialog.RegistroPublicidadDialog;
import com.example.appgestion.modules.publicidad.model.PublicidadModel;
import com.example.appgestion.modules.publicidad.dialog.SeleccionarClienteDialog;
import com.example.appgestion.modules.publicidad.dialog.SeleccionarDepartamentoDialog;
import com.example.appgestion.modules.publicidad.dialog.SeleccionarZonaDialog;
import com.google.firebase.database.*;
import java.util.ArrayList;
import java.util.List;

public class Publicidad extends AppCompatActivity implements
        PublicidadAdapter.OnPublicidadClickListener,  // <- INTERFAZ CORRECTA
        RegistroPublicidadDialog.OnPublicidadGuardadoListener,
        SeleccionarClienteDialog.OnClienteSeleccionadoListener,
        SeleccionarDepartamentoDialog.OnDepartamentoSeleccionadoListener,
        SeleccionarZonaDialog.OnZonaSeleccionadoListener {

    private RecyclerView rvPublicidadPubli;
    private EditText edtBuscarPubli, edtCodigoPubli, edtNombrePublicidadPubli;
    private EditText edtClientePubli, edtDepartamentoPubli, edtZonaPubli, edtCallePubli;
    private TextView tvEstadoBadgePubli;
    private Button btnAgregarPubli, btnModificarPubli, btnEliminarPubli,
            btnInactivarPubli, btnReactivarPubli, btnGuardarPubli, btnCancelarPubli, btnSalirPubli;
    private ImageButton btnBuscaClientePubli, btnBuscaDepartamentoPubli, btnBuscaZonaPubli;

    // Agregar estas vistas para controlar la visibilidad
    private LinearLayout filaModificarEliminar, filaInactivarReactivar, filaGuardarCancelar;

    private PublicidadAdapter adapter;
    private List<PublicidadModel> publicidadList;
    private List<PublicidadModel> publicidadFiltrada;
    private DatabaseReference publicidadRef;
    private PublicidadModel publicidadSeleccionada;

    // Variables para edición
    private String nombreOriginal, calleOriginal;
    private String clienteCodigoOriginal, clienteNombreOriginal;
    private String departamentoCodigoOriginal, departamentoNombreOriginal;
    private String zonaCodigoOriginal, zonaNombreOriginal;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_publicidad);

        // Inicializar Firebase
        publicidadRef = FirebaseDatabase.getInstance().getReference("publicidad");

        // Inicializar listas
        publicidadList = new ArrayList<>();
        publicidadFiltrada = new ArrayList<>();

        // Inicializar vistas
        initViews();
        configurarRecyclerView();
        configurarEventos();
        cargarPublicidad();

        // Estado inicial
        modoVisualizacion();
    }

    private void initViews() {
        rvPublicidadPubli = findViewById(R.id.rvPublicidadPubli);
        edtBuscarPubli = findViewById(R.id.edtBuscarPubli);
        edtCodigoPubli = findViewById(R.id.edtCodigoPubli);
        edtNombrePublicidadPubli = findViewById(R.id.edtNombrePublicidadPubli);
        edtClientePubli = findViewById(R.id.edtClientePubli);
        edtDepartamentoPubli = findViewById(R.id.edtDepartamentoPubli);
        edtZonaPubli = findViewById(R.id.edtZonaPubli);
        edtCallePubli = findViewById(R.id.edtCallePubli);
        tvEstadoBadgePubli = findViewById(R.id.tvEstadoBadgePubli);

        btnAgregarPubli = findViewById(R.id.btnAgregarPubli);
        btnModificarPubli = findViewById(R.id.btnModificarPubli);
        btnEliminarPubli = findViewById(R.id.btnEliminarPubli);
        btnInactivarPubli = findViewById(R.id.btnInactivarPubli);
        btnReactivarPubli = findViewById(R.id.btnReactivarPubli);
        btnGuardarPubli = findViewById(R.id.btnGuardarPubli);
        btnCancelarPubli = findViewById(R.id.btnCancelarPubli);
        btnSalirPubli = findViewById(R.id.btnSalirPubli);

        btnBuscaClientePubli = findViewById(R.id.btnBuscaClientePubli);
        btnBuscaDepartamentoPubli = findViewById(R.id.btnBuscaDepartamentoPubli);
        btnBuscaZonaPubli = findViewById(R.id.btnBuscaZonaPubli);

        // Inicializar los LinearLayouts (debes agregar estos IDs en tu layout)
        filaModificarEliminar = findViewById(R.id.filaModificarEliminar);
        filaInactivarReactivar = findViewById(R.id.filaInactivarReactivar);
        filaGuardarCancelar = findViewById(R.id.filaGuardarCancelar);
    }

    private void configurarRecyclerView() {
        adapter = new PublicidadAdapter(publicidadFiltrada, this); // <- this implementa la interfaz correcta
        rvPublicidadPubli.setLayoutManager(new LinearLayoutManager(this));
        rvPublicidadPubli.setAdapter(adapter);
    }

    private void configurarEventos() {
        btnAgregarPubli.setOnClickListener(v -> mostrarDialogRegistro());
        btnSalirPubli.setOnClickListener(v -> finish());

        btnModificarPubli.setOnClickListener(v -> modoEdicion());
        btnCancelarPubli.setOnClickListener(v -> cancelarEdicion());
        btnGuardarPubli.setOnClickListener(v -> guardarCambios());

        btnEliminarPubli.setOnClickListener(v -> eliminarPublicidad());
        btnInactivarPubli.setOnClickListener(v -> inactivarPublicidad());
        btnReactivarPubli.setOnClickListener(v -> reactivarPublicidad());

        // Botones de búsqueda (solo visibles en modo edición)
        btnBuscaClientePubli.setOnClickListener(v -> mostrarDialogSeleccionarCliente());
        btnBuscaDepartamentoPubli.setOnClickListener(v -> mostrarDialogSeleccionarDepartamento());
        btnBuscaZonaPubli.setOnClickListener(v -> mostrarDialogSeleccionarZona());

        // Configurar buscador
        edtBuscarPubli.addTextChangedListener(new android.text.TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                filtrarPublicidad(s.toString());
            }
            @Override public void afterTextChanged(android.text.Editable s) {}
        });
    }

    private void cargarPublicidad() {
        publicidadRef.orderByChild("nombre").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                publicidadList.clear();
                for (DataSnapshot dataSnapshot : snapshot.getChildren()) {
                    PublicidadModel publicidad = dataSnapshot.getValue(PublicidadModel.class);
                    if (publicidad != null && !"*".equals(publicidad.getEstadoRegistro())) {
                        publicidadList.add(publicidad);
                    }
                }
                filtrarPublicidad(edtBuscarPubli.getText().toString());
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(Publicidad.this, "Error al cargar publicidad", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void filtrarPublicidad(String texto) {
        publicidadFiltrada.clear();
        if (texto.isEmpty()) {
            publicidadFiltrada.addAll(publicidadList);
        } else {
            for (PublicidadModel publicidad : publicidadList) {
                if (publicidad.getNombre().toLowerCase().contains(texto.toLowerCase()) ||
                        publicidad.getCodigo().toLowerCase().contains(texto.toLowerCase()) ||
                        publicidad.getClienteNombre().toLowerCase().contains(texto.toLowerCase())) {
                    publicidadFiltrada.add(publicidad);
                }
            }
        }
        adapter.updateList(publicidadFiltrada);
    }

    private void mostrarDialogRegistro() {
        RegistroPublicidadDialog dialog = new RegistroPublicidadDialog();
        dialog.show(getSupportFragmentManager(), "RegistroPublicidadDialog");
    }

    private void mostrarDialogSeleccionarCliente() {
        SeleccionarClienteDialog dialog = new SeleccionarClienteDialog();
        dialog.setOnClienteSeleccionadoListener(this);
        dialog.show(getSupportFragmentManager(), "SeleccionarClienteDialog");
    }

    private void mostrarDialogSeleccionarDepartamento() {
        SeleccionarDepartamentoDialog dialog = new SeleccionarDepartamentoDialog();
        dialog.setOnDepartamentoSeleccionadoListener(this);
        dialog.show(getSupportFragmentManager(), "SeleccionarDepartamentoDialog");
    }

    private void mostrarDialogSeleccionarZona() {
        SeleccionarZonaDialog dialog = new SeleccionarZonaDialog();
        dialog.setOnZonaSeleccionadoListener(this);
        dialog.show(getSupportFragmentManager(), "SeleccionarZonaDialog");
    }

    // IMPLEMENTACIÓN CORRECTA DEL MÉTODO DE LA INTERFAZ
    @Override
    public void onPublicidadClick(PublicidadModel publicidad) {
        publicidadSeleccionada = publicidad;
        mostrarDetallesPublicidad(publicidad);
        actualizarEstadoBotones();
    }

    private void mostrarDetallesPublicidad(PublicidadModel publicidad) {
        edtCodigoPubli.setText(publicidad.getCodigo());
        edtNombrePublicidadPubli.setText(publicidad.getNombre());
        edtClientePubli.setText(publicidad.getClienteNombre());
        edtDepartamentoPubli.setText(publicidad.getDepartamentoNombre());
        edtZonaPubli.setText(publicidad.getZonaNombre());
        edtCallePubli.setText(publicidad.getCalleUbicacion());

        String estado = publicidad.getEstadoRegistro();
        if ("A".equals(estado)) {
            tvEstadoBadgePubli.setText("Activo");
            tvEstadoBadgePubli.setBackgroundColor(getColor(R.color.gold));
        } else if ("I".equals(estado)) {
            tvEstadoBadgePubli.setText("Inactivo");
            tvEstadoBadgePubli.setBackgroundColor(getColor(R.color.gray));
        }

        // Guardar valores originales
        guardarValoresOriginales(publicidad);

        // Siempre en modo visualización al mostrar detalles
        modoVisualizacion();
    }

    private void guardarValoresOriginales(PublicidadModel publicidad) {
        nombreOriginal = publicidad.getNombre();
        calleOriginal = publicidad.getCalleUbicacion();
        clienteCodigoOriginal = publicidad.getClienteCodigo();
        clienteNombreOriginal = publicidad.getClienteNombre();
        departamentoCodigoOriginal = publicidad.getDepartamentoCodigo();
        departamentoNombreOriginal = publicidad.getDepartamentoNombre();
        zonaCodigoOriginal = publicidad.getZonaCodigo();
        zonaNombreOriginal = publicidad.getZonaNombre();
    }

    // MODO VISUALIZACIÓN: Campos inhabilitados, solo botones Modificar/Eliminar visibles
    private void modoVisualizacion() {
        // Campos inhabilitados
        edtNombrePublicidadPubli.setEnabled(false);
        edtCallePubli.setEnabled(false);
        edtCodigoPubli.setEnabled(false);

        // Ocultar botones de búsqueda
        btnBuscaClientePubli.setVisibility(View.GONE);
        btnBuscaDepartamentoPubli.setVisibility(View.GONE);
        btnBuscaZonaPubli.setVisibility(View.GONE);

        // Mostrar solo Modificar/Eliminar
        filaModificarEliminar.setVisibility(View.VISIBLE);
        filaInactivarReactivar.setVisibility(View.GONE);
        filaGuardarCancelar.setVisibility(View.GONE);

        // Si hay publicidad seleccionada, actualizar estado de botones
        if (publicidadSeleccionada != null) {
            actualizarEstadoBotones();
        }
    }

    // MODO EDICIÓN: Campos habilitados, botones de acción visibles
    private void modoEdicion() {
        if (publicidadSeleccionada != null) {
            // Campos habilitados (excepto código)
            edtNombrePublicidadPubli.setEnabled(true);
            edtCallePubli.setEnabled(true);
            edtCodigoPubli.setEnabled(false); // El código nunca se puede editar

            // Mostrar botones de búsqueda
            btnBuscaClientePubli.setVisibility(View.VISIBLE);
            btnBuscaDepartamentoPubli.setVisibility(View.VISIBLE);
            btnBuscaZonaPubli.setVisibility(View.VISIBLE);

            // Ocultar Modificar/Eliminar, mostrar los demás botones
            filaModificarEliminar.setVisibility(View.GONE);
            filaInactivarReactivar.setVisibility(View.VISIBLE);
            filaGuardarCancelar.setVisibility(View.VISIBLE);

            // Actualizar estado de botones Inactivar/Reactivar
            actualizarEstadoBotonesEdicion();
        }
    }

    private void guardarCambios() {
        if (publicidadSeleccionada != null) {
            String nuevoNombre = edtNombrePublicidadPubli.getText().toString().trim();
            String nuevaCalle = edtCallePubli.getText().toString().trim();

            if (nuevoNombre.isEmpty()) {
                edtNombrePublicidadPubli.setError("Ingrese el nombre de la publicidad");
                return;
            }
            if (nuevaCalle.isEmpty()) {
                edtCallePubli.setError("Ingrese la calle de ubicación");
                return;
            }

            publicidadSeleccionada.setNombre(nuevoNombre);
            publicidadSeleccionada.setCalleUbicacion(nuevaCalle);
            publicidadSeleccionada.setClienteCodigo(clienteCodigoOriginal);
            publicidadSeleccionada.setClienteNombre(clienteNombreOriginal);
            publicidadSeleccionada.setDepartamentoCodigo(departamentoCodigoOriginal);
            publicidadSeleccionada.setDepartamentoNombre(departamentoNombreOriginal);
            publicidadSeleccionada.setZonaCodigo(zonaCodigoOriginal);
            publicidadSeleccionada.setZonaNombre(zonaNombreOriginal);

            publicidadRef.child(publicidadSeleccionada.getCodigo()).setValue(publicidadSeleccionada)
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(this, "Publicidad actualizada", Toast.LENGTH_SHORT).show();
                        // Actualizar valores originales
                        nombreOriginal = nuevoNombre;
                        calleOriginal = nuevaCalle;
                        modoVisualizacion();
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(this, "Error al actualizar", Toast.LENGTH_SHORT).show();
                    });
        }
    }

    private void cancelarEdicion() {
        if (publicidadSeleccionada != null) {
            // Restaurar los valores originales
            edtNombrePublicidadPubli.setText(nombreOriginal);
            edtCallePubli.setText(calleOriginal);
            edtClientePubli.setText(clienteNombreOriginal);
            edtDepartamentoPubli.setText(departamentoNombreOriginal);
            edtZonaPubli.setText(zonaNombreOriginal);

            // Restaurar el objeto si tenía cambios no guardados
            if (publicidadSeleccionada != null) {
                publicidadSeleccionada.setNombre(nombreOriginal);
                publicidadSeleccionada.setCalleUbicacion(calleOriginal);
                publicidadSeleccionada.setClienteNombre(clienteNombreOriginal);
                publicidadSeleccionada.setDepartamentoNombre(departamentoNombreOriginal);
                publicidadSeleccionada.setZonaNombre(zonaNombreOriginal);
            }

            Toast.makeText(this, "Cambios cancelados", Toast.LENGTH_SHORT).show();
        }

        // Volver al modo visualización
        modoVisualizacion();
    }

    private void eliminarPublicidad() {
        if (publicidadSeleccionada != null) {
            new AlertDialog.Builder(this)
                    .setTitle("Confirmar Eliminación")
                    .setMessage("¿Está seguro de eliminar la publicidad " + publicidadSeleccionada.getNombre() + "?")
                    .setPositiveButton("Eliminar", (dialog, which) -> {
                        publicidadSeleccionada.setEstadoRegistro("*");
                        publicidadRef.child(publicidadSeleccionada.getCodigo()).setValue(publicidadSeleccionada)
                                .addOnSuccessListener(aVoid -> {
                                    Toast.makeText(this, "Publicidad eliminada", Toast.LENGTH_SHORT).show();
                                    limpiarDetalles();
                                });
                    })
                    .setNegativeButton("Cancelar", null)
                    .show();
        }
    }

    private void inactivarPublicidad() {
        if (publicidadSeleccionada != null && "A".equals(publicidadSeleccionada.getEstadoRegistro())) {
            publicidadSeleccionada.setEstadoRegistro("I");
            publicidadRef.child(publicidadSeleccionada.getCodigo()).setValue(publicidadSeleccionada)
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(this, "Publicidad inactivada", Toast.LENGTH_SHORT).show();
                        mostrarDetallesPublicidad(publicidadSeleccionada);
                    });
        }
    }

    private void reactivarPublicidad() {
        if (publicidadSeleccionada != null && "I".equals(publicidadSeleccionada.getEstadoRegistro())) {
            publicidadSeleccionada.setEstadoRegistro("A");
            publicidadRef.child(publicidadSeleccionada.getCodigo()).setValue(publicidadSeleccionada)
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(this, "Publicidad reactivada", Toast.LENGTH_SHORT).show();
                        mostrarDetallesPublicidad(publicidadSeleccionada);
                    });
        }
    }

    private void actualizarEstadoBotones() {
        boolean tieneSeleccion = publicidadSeleccionada != null;
        btnModificarPubli.setEnabled(tieneSeleccion);
        btnEliminarPubli.setEnabled(tieneSeleccion);
    }

    private void actualizarEstadoBotonesEdicion() {
        if (publicidadSeleccionada != null) {
            btnInactivarPubli.setEnabled("A".equals(publicidadSeleccionada.getEstadoRegistro()));
            btnReactivarPubli.setEnabled("I".equals(publicidadSeleccionada.getEstadoRegistro()));
        }
    }

    private void limpiarDetalles() {
        edtCodigoPubli.setText("");
        edtNombrePublicidadPubli.setText("");
        edtClientePubli.setText("");
        edtDepartamentoPubli.setText("");
        edtZonaPubli.setText("");
        edtCallePubli.setText("");
        tvEstadoBadgePubli.setText("Activo");
        tvEstadoBadgePubli.setBackgroundColor(getColor(R.color.gold));
        publicidadSeleccionada = null;
        modoVisualizacion();
    }

    // Implementación de las interfaces de selección
    @Override
    public void onClienteSeleccionado(com.example.appgestion.modules.clientes.model.Cliente cliente) {
        clienteCodigoOriginal = cliente.getCodigo();
        clienteNombreOriginal = cliente.getNombre();
        edtClientePubli.setText(clienteNombreOriginal);
    }

    @Override
    public void onDepartamentoSeleccionado(com.example.appgestion.modules.departamentos.model.Departamento departamento) {
        departamentoCodigoOriginal = departamento.getCodigo();
        departamentoNombreOriginal = departamento.getNombre();
        edtDepartamentoPubli.setText(departamentoNombreOriginal);
    }

    @Override
    public void onZonaSeleccionado(com.example.appgestion.modules.zonas.model.Zona zona) {
        zonaCodigoOriginal = zona.getCodigo();
        zonaNombreOriginal = zona.getNombre();
        edtZonaPubli.setText(zonaNombreOriginal);
    }

    @Override
    public void onPublicidadGuardado() {
        cargarPublicidad(); // Recargar la lista
        Toast.makeText(this, "Publicidad guardada exitosamente", Toast.LENGTH_SHORT).show();
    }
}