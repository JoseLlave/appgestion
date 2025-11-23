// modules/publicidad/dialog/RegistroPublicidadDialog.java
package com.example.appgestion.modules.publicidad.dialog;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;
import com.example.appgestion.R;
import com.example.appgestion.modules.publicidad.model.PublicidadModel;
import com.google.firebase.database.*;

public class RegistroPublicidadDialog extends DialogFragment implements
        SeleccionarClienteDialog.OnClienteSeleccionadoListener,
        SeleccionarDepartamentoDialog.OnDepartamentoSeleccionadoListener,
        SeleccionarZonaDialog.OnZonaSeleccionadoListener {

    private EditText edtCodigoPublicidadDialog, edtNombrePublicidadDialog;
    private EditText edtClientePublicidadDialog, edtDepartamentoPublicidadDialog, edtZonaPublicidadDialog;
    private EditText edtCallePublicidadDialog;
    private ImageButton btnBuscarClienteDialog, btnBuscarDepartamentoDialog, btnBuscarZonaDialog;

    private View dialogView; // <- AGREGAR ESTA VARIABLE

    private OnPublicidadGuardadoListener listener;
    private DatabaseReference publicidadRef;

    private String clienteCodigo, clienteNombre;
    private String departamentoCodigo, departamentoNombre;
    private String zonaCodigo, zonaNombre;

    public interface OnPublicidadGuardadoListener {
        void onPublicidadGuardado();
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        if (context instanceof OnPublicidadGuardadoListener) {
            listener = (OnPublicidadGuardadoListener) context;
        }
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
        LayoutInflater inflater = requireActivity().getLayoutInflater();
        dialogView = inflater.inflate(R.layout.dialog_registro_publicidad, null); // <- USAR dialogView

        // Inicializar Firebase
        publicidadRef = FirebaseDatabase.getInstance().getReference("publicidad");

        // Inicializar vistas
        initViews();
        generarCodigoAutomatico();
        configurarEventos();

        builder.setView(dialogView);
        return builder.create();
    }

    private void initViews() {
        edtCodigoPublicidadDialog = dialogView.findViewById(R.id.edtCodigoPublicidadDialog);
        edtNombrePublicidadDialog = dialogView.findViewById(R.id.edtNombrePublicidadDialog);
        edtClientePublicidadDialog = dialogView.findViewById(R.id.edtClientePublicidadDialog);
        edtDepartamentoPublicidadDialog = dialogView.findViewById(R.id.edtDepartamentoPublicidadDialog);
        edtZonaPublicidadDialog = dialogView.findViewById(R.id.edtZonaPublicidadDialog);
        edtCallePublicidadDialog = dialogView.findViewById(R.id.edtCallePublicidadDialog);

        btnBuscarClienteDialog = dialogView.findViewById(R.id.btnBuscarClienteDialog);
        btnBuscarDepartamentoDialog = dialogView.findViewById(R.id.btnBuscarDepartamentoDialog);
        btnBuscarZonaDialog = dialogView.findViewById(R.id.btnBuscarZonaDialog);
    }

    private void generarCodigoAutomatico() {
        publicidadRef.orderByKey().limitToLast(1).get().addOnCompleteListener(task -> {
            if (task.isSuccessful() && task.getResult().getChildren().iterator().hasNext()) {
                // Obtener el último código y incrementar
                String ultimoCodigo = task.getResult().getChildren().iterator().next().getKey();
                if (ultimoCodigo != null && ultimoCodigo.startsWith("PUB-")) {
                    try {
                        int numero = Integer.parseInt(ultimoCodigo.substring(4));
                        String nuevoCodigo = String.format("PUB-%05d", numero + 1);
                        edtCodigoPublicidadDialog.setText(nuevoCodigo);
                    } catch (NumberFormatException e) {
                        generarPrimerCodigo();
                    }
                } else {
                    generarPrimerCodigo();
                }
            } else {
                generarPrimerCodigo();
            }
        });
    }

    private void generarPrimerCodigo() {
        edtCodigoPublicidadDialog.setText("PUB-00001");
    }

    private void configurarEventos() {
        // Botones de búsqueda
        btnBuscarClienteDialog.setOnClickListener(v -> mostrarDialogSeleccionarCliente());
        btnBuscarDepartamentoDialog.setOnClickListener(v -> mostrarDialogSeleccionarDepartamento());
        btnBuscarZonaDialog.setOnClickListener(v -> mostrarDialogSeleccionarZona());

        // Botones del diálogo - USAR dialogView
        dialogView.findViewById(R.id.btnCancelarPublicidadDialog).setOnClickListener(v -> dismiss());
        dialogView.findViewById(R.id.btnGuardarPublicidadDialog).setOnClickListener(v -> guardarPublicidad());
    }

    private void mostrarDialogSeleccionarCliente() {
        SeleccionarClienteDialog dialog = new SeleccionarClienteDialog();
        dialog.setOnClienteSeleccionadoListener(this);
        dialog.show(getParentFragmentManager(), "SeleccionarClienteDialog");
    }

    private void mostrarDialogSeleccionarDepartamento() {
        SeleccionarDepartamentoDialog dialog = new SeleccionarDepartamentoDialog();
        dialog.setOnDepartamentoSeleccionadoListener(this);
        dialog.show(getParentFragmentManager(), "SeleccionarDepartamentoDialog");
    }

    private void mostrarDialogSeleccionarZona() {
        SeleccionarZonaDialog dialog = new SeleccionarZonaDialog();
        dialog.setOnZonaSeleccionadoListener(this);
        dialog.show(getParentFragmentManager(), "SeleccionarZonaDialog");
    }

    @Override
    public void onClienteSeleccionado(com.example.appgestion.modules.clientes.model.Cliente cliente) {
        this.clienteCodigo = cliente.getCodigo();
        this.clienteNombre = cliente.getNombre();
        edtClientePublicidadDialog.setText(clienteNombre);
    }

    @Override
    public void onDepartamentoSeleccionado(com.example.appgestion.modules.departamentos.model.Departamento departamento) {
        this.departamentoCodigo = departamento.getCodigo();
        this.departamentoNombre = departamento.getNombre();
        edtDepartamentoPublicidadDialog.setText(departamentoNombre);
    }

    @Override
    public void onZonaSeleccionado(com.example.appgestion.modules.zonas.model.Zona zona) {
        this.zonaCodigo = zona.getCodigo();
        this.zonaNombre = zona.getNombre();
        edtZonaPublicidadDialog.setText(zonaNombre);
    }

    private void guardarPublicidad() {
        String codigo = edtCodigoPublicidadDialog.getText().toString().trim();
        String nombre = edtNombrePublicidadDialog.getText().toString().trim();
        String calle = edtCallePublicidadDialog.getText().toString().trim();

        // Validaciones
        if (nombre.isEmpty()) {
            edtNombrePublicidadDialog.setError("Ingrese el nombre de la publicidad");
            return;
        }
        if (clienteCodigo == null) {
            edtClientePublicidadDialog.setError("Seleccione un cliente");
            return;
        }
        if (zonaCodigo == null) {
            edtZonaPublicidadDialog.setError("Seleccione una zona");
            return;
        }
        if (calle.isEmpty()) {
            edtCallePublicidadDialog.setError("Ingrese la calle de ubicación");
            return;
        }

        // Crear nueva publicidad
        PublicidadModel publicidad = new PublicidadModel(
                codigo, nombre, clienteCodigo, clienteNombre,
                departamentoCodigo, departamentoNombre, zonaCodigo, zonaNombre,
                calle, "A"
        );

        // Guardar en Firebase
        publicidadRef.child(codigo).setValue(publicidad)
                .addOnSuccessListener(aVoid -> {
                    if (listener != null) {
                        listener.onPublicidadGuardado();
                    }
                    dismiss();
                })
                .addOnFailureListener(e -> {
                    // Manejar error
                });
    }
}