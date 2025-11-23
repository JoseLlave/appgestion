package com.example.appgestion.modules.clientes;

import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.appgestion.R;
import com.example.appgestion.modules.clientes.adapter.ClienteAdapter;
import com.example.appgestion.modules.clientes.dialog.RegistroClienteDialog;
import com.example.appgestion.modules.clientes.model.Cliente;
import com.google.firebase.database.*;
import java.util.ArrayList;
import java.util.List;

public class Clientes extends AppCompatActivity implements
        ClienteAdapter.OnClienteClickListener,
        RegistroClienteDialog.OnClienteGuardadoListener {

    private RecyclerView rvClientesCli;
    private EditText edtBuscarCli, edtCodigoCli, edtNombreCli;
    private TextView tvEstadoBadgeCli;
    private Button btnAgregarCli, btnModificarCli, btnEliminarCli,
            btnInactivarCli, btnReactivarCli, btnGuardarCli, btnCancelarCli, btnSalirCli;

    // Agregar estas vistas para controlar la visibilidad
    private LinearLayout filaModificarEliminar, filaInactivarReactivar, filaGuardarCancelar;

    private ClienteAdapter adapter;
    private List<Cliente> clientesList;
    private List<Cliente> clientesFiltrados;
    private DatabaseReference clientesRef;
    private Cliente clienteSeleccionado;
    private String nombreOriginal;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_clientes);

        // Inicializar Firebase
        clientesRef = FirebaseDatabase.getInstance().getReference("clientes");

        // Inicializar listas
        clientesList = new ArrayList<>();
        clientesFiltrados = new ArrayList<>();

        // Inicializar vistas
        initViews();
        configurarRecyclerView();
        configurarEventos();
        cargarClientes();

        // Estado inicial
        modoVisualizacion();
    }

    private void initViews() {
        rvClientesCli = findViewById(R.id.rvClientesCli);
        edtBuscarCli = findViewById(R.id.edtBuscarCli);
        edtCodigoCli = findViewById(R.id.edtCodigoCli);
        edtNombreCli = findViewById(R.id.edtNombreCli);
        tvEstadoBadgeCli = findViewById(R.id.tvEstadoBadgeCli);

        btnAgregarCli = findViewById(R.id.btnAgregarCli);
        btnModificarCli = findViewById(R.id.btnModificarCli);
        btnEliminarCli = findViewById(R.id.btnEliminarCli);
        btnInactivarCli = findViewById(R.id.btnInactivarCli);
        btnReactivarCli = findViewById(R.id.btnReactivarCli);
        btnGuardarCli = findViewById(R.id.btnGuardarCli);
        btnCancelarCli = findViewById(R.id.btnCancelarCli);
        btnSalirCli = findViewById(R.id.btnSalirCli);

        // Inicializar los LinearLayouts
        filaModificarEliminar = findViewById(R.id.filaModificarEliminar);
        filaInactivarReactivar = findViewById(R.id.filaInactivarReactivar);
        filaGuardarCancelar = findViewById(R.id.filaGuardarCancelar);
    }

    private void configurarRecyclerView() {
        adapter = new ClienteAdapter(clientesFiltrados, this);
        rvClientesCli.setLayoutManager(new LinearLayoutManager(this));
        rvClientesCli.setAdapter(adapter);
    }

    private void configurarEventos() {
        btnAgregarCli.setOnClickListener(v -> mostrarDialogRegistro());
        btnSalirCli.setOnClickListener(v -> finish());

        btnModificarCli.setOnClickListener(v -> modoEdicion());
        btnCancelarCli.setOnClickListener(v -> cancelarEdicion());
        btnGuardarCli.setOnClickListener(v -> guardarCambios());

        btnEliminarCli.setOnClickListener(v -> eliminarCliente());
        btnInactivarCli.setOnClickListener(v -> inactivarCliente());
        btnReactivarCli.setOnClickListener(v -> reactivarCliente());

        // Configurar buscador
        edtBuscarCli.addTextChangedListener(new android.text.TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                filtrarClientes(s.toString());
            }
            @Override public void afterTextChanged(android.text.Editable s) {}
        });
    }

    private void cargarClientes() {
        clientesRef.orderByChild("nombre").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                clientesList.clear();
                for (DataSnapshot dataSnapshot : snapshot.getChildren()) {
                    Cliente cliente = dataSnapshot.getValue(Cliente.class);
                    if (cliente != null && !"*".equals(cliente.getEstadoRegistro())) {
                        clientesList.add(cliente);
                    }
                }
                filtrarClientes(edtBuscarCli.getText().toString());
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(Clientes.this, "Error al cargar clientes", Toast.LENGTH_SHORT).show();
            }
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

    private void mostrarDialogRegistro() {
        RegistroClienteDialog dialog = new RegistroClienteDialog();
        dialog.show(getSupportFragmentManager(), "RegistroClienteDialog");
    }

    @Override
    public void onClienteClick(Cliente cliente) {
        clienteSeleccionado = cliente;
        mostrarDetallesCliente(cliente);
        actualizarEstadoBotones();
    }

    private void mostrarDetallesCliente(Cliente cliente) {
        edtCodigoCli.setText(cliente.getCodigo());
        edtNombreCli.setText(cliente.getNombre());

        String estado = cliente.getEstadoRegistro();
        if ("A".equals(estado)) {
            tvEstadoBadgeCli.setText("Activo");
            tvEstadoBadgeCli.setBackgroundColor(getColor(R.color.gold));
        } else if ("I".equals(estado)) {
            tvEstadoBadgeCli.setText("Inactivo");
            tvEstadoBadgeCli.setBackgroundColor(getColor(R.color.gray));
        }

        nombreOriginal = cliente.getNombre();

        // Siempre en modo visualización al mostrar detalles
        modoVisualizacion();
    }

    // MODO VISUALIZACIÓN: Campos inhabilitados, solo botones Modificar/Eliminar visibles
    private void modoVisualizacion() {
        // Campos inhabilitados
        edtNombreCli.setEnabled(false);
        edtCodigoCli.setEnabled(false);

        // Mostrar solo Modificar/Eliminar
        filaModificarEliminar.setVisibility(View.VISIBLE);
        filaInactivarReactivar.setVisibility(View.GONE);
        filaGuardarCancelar.setVisibility(View.GONE);

        // Si hay cliente seleccionado, actualizar estado de botones
        if (clienteSeleccionado != null) {
            actualizarEstadoBotones();
        }
    }

    // MODO EDICIÓN: Campos habilitados, botones de acción visibles
    private void modoEdicion() {
        if (clienteSeleccionado != null) {
            // Campos habilitados (excepto código)
            edtNombreCli.setEnabled(true);
            edtCodigoCli.setEnabled(false); // El código nunca se puede editar

            // Ocultar Modificar/Eliminar, mostrar los demás botones
            filaModificarEliminar.setVisibility(View.GONE);
            filaInactivarReactivar.setVisibility(View.VISIBLE);
            filaGuardarCancelar.setVisibility(View.VISIBLE);

            // Actualizar estado de botones Inactivar/Reactivar
            actualizarEstadoBotonesEdicion();
        }
    }

    private void guardarCambios() {
        if (clienteSeleccionado != null) {
            String nuevoNombre = edtNombreCli.getText().toString().trim();

            if (nuevoNombre.isEmpty()) {
                edtNombreCli.setError("Ingrese el nombre del cliente");
                return;
            }

            clienteSeleccionado.setNombre(nuevoNombre);

            clientesRef.child(clienteSeleccionado.getCodigo()).setValue(clienteSeleccionado)
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(this, "Cliente actualizado", Toast.LENGTH_SHORT).show();
                        // Actualizar el nombre original con el nuevo valor guardado
                        nombreOriginal = nuevoNombre; // <- ACTUALIZAR VALOR ORIGINAL
                        modoVisualizacion();
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(this, "Error al actualizar", Toast.LENGTH_SHORT).show();
                    });
        }
    }
    private void eliminarCliente() {
        if (clienteSeleccionado != null) {
            new AlertDialog.Builder(this)
                    .setTitle("Confirmar Eliminación")
                    .setMessage("¿Está seguro de eliminar el cliente " + clienteSeleccionado.getNombre() + "?")
                    .setPositiveButton("Eliminar", (dialog, which) -> {
                        clienteSeleccionado.setEstadoRegistro("*");
                        clientesRef.child(clienteSeleccionado.getCodigo()).setValue(clienteSeleccionado)
                                .addOnSuccessListener(aVoid -> {
                                    Toast.makeText(this, "Cliente eliminado", Toast.LENGTH_SHORT).show();
                                    limpiarDetalles();
                                });
                    })
                    .setNegativeButton("Cancelar", null)
                    .show();
        }
    }

    private void inactivarCliente() {
        if (clienteSeleccionado != null && "A".equals(clienteSeleccionado.getEstadoRegistro())) {
            clienteSeleccionado.setEstadoRegistro("I");
            clientesRef.child(clienteSeleccionado.getCodigo()).setValue(clienteSeleccionado)
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(this, "Cliente inactivado", Toast.LENGTH_SHORT).show();
                        mostrarDetallesCliente(clienteSeleccionado);
                    });
        }
    }

    private void reactivarCliente() {
        if (clienteSeleccionado != null && "I".equals(clienteSeleccionado.getEstadoRegistro())) {
            clienteSeleccionado.setEstadoRegistro("A");
            clientesRef.child(clienteSeleccionado.getCodigo()).setValue(clienteSeleccionado)
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(this, "Cliente reactivado", Toast.LENGTH_SHORT).show();
                        mostrarDetallesCliente(clienteSeleccionado);
                    });
        }
    }

    private void actualizarEstadoBotones() {
        boolean tieneSeleccion = clienteSeleccionado != null;
        btnModificarCli.setEnabled(tieneSeleccion);
        btnEliminarCli.setEnabled(tieneSeleccion);
    }

    private void actualizarEstadoBotonesEdicion() {
        if (clienteSeleccionado != null) {
            btnInactivarCli.setEnabled("A".equals(clienteSeleccionado.getEstadoRegistro()));
            btnReactivarCli.setEnabled("I".equals(clienteSeleccionado.getEstadoRegistro()));
        }
    }

    private void limpiarDetalles() {
        edtCodigoCli.setText("");
        edtNombreCli.setText("");
        tvEstadoBadgeCli.setText("Activo");
        tvEstadoBadgeCli.setBackgroundColor(getColor(R.color.gold));
        clienteSeleccionado = null;
        modoVisualizacion();
    }

    private void cancelarEdicion() {
        if (clienteSeleccionado != null) {
            // Restaurar el valor original
            edtNombreCli.setText(nombreOriginal);

            // Si el cliente tenía cambios no guardados, restaurar también el objeto
            if (clienteSeleccionado != null) {
                clienteSeleccionado.setNombre(nombreOriginal);
            }

            Toast.makeText(this, "Cambios cancelados", Toast.LENGTH_SHORT).show();
        }

        // Volver al modo visualización
        modoVisualizacion();
    }

    @Override
    public void onClienteGuardado() {
        cargarClientes(); // Recargar la lista
        Toast.makeText(this, "Cliente guardado exitosamente", Toast.LENGTH_SHORT).show();
    }
}