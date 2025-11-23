// modules/clientes/dialog/RegistroClienteDialog.java
package com.example.appgestion.modules.clientes.dialog;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;
import com.example.appgestion.R;
import com.example.appgestion.modules.clientes.model.Cliente;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class RegistroClienteDialog extends DialogFragment {
    private EditText edtCodigoClienteDialog, edtNombreClienteDialog;
    private OnClienteGuardadoListener listener;
    private DatabaseReference clientesRef;

    public interface OnClienteGuardadoListener {
        void onClienteGuardado();
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        if (context instanceof OnClienteGuardadoListener) {
            listener = (OnClienteGuardadoListener) context;
        }
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
        LayoutInflater inflater = requireActivity().getLayoutInflater();
        View view = inflater.inflate(R.layout.dialog_registro_cliente, null);

        // Inicializar Firebase
        clientesRef = FirebaseDatabase.getInstance().getReference("clientes");

        // Inicializar vistas
        edtCodigoClienteDialog = view.findViewById(R.id.edtCodigoClienteDialog);
        edtNombreClienteDialog = view.findViewById(R.id.edtNombreClienteDialog);

        // Generar código automático
        generarCodigoAutomatico();

        // Configurar botones
        view.findViewById(R.id.btnCancelarClienteDialog).setOnClickListener(v -> dismiss());
        view.findViewById(R.id.btnGuardarClienteDialog).setOnClickListener(v -> guardarCliente());

        builder.setView(view);
        return builder.create();
    }

    private void generarCodigoAutomatico() {
        clientesRef.orderByKey().limitToLast(1).get().addOnCompleteListener(task -> {
            if (task.isSuccessful() && task.getResult().getChildren().iterator().hasNext()) {
                // Obtener el último código y incrementar
                String ultimoCodigo = task.getResult().getChildren().iterator().next().getKey();
                if (ultimoCodigo != null && ultimoCodigo.startsWith("CLI-")) {
                    try {
                        int numero = Integer.parseInt(ultimoCodigo.substring(4));
                        String nuevoCodigo = String.format("CLI-%05d", numero + 1);
                        edtCodigoClienteDialog.setText(nuevoCodigo);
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
        edtCodigoClienteDialog.setText("CLI-00001");
    }

    private void guardarCliente() {
        String codigo = edtCodigoClienteDialog.getText().toString().trim();
        String nombre = edtNombreClienteDialog.getText().toString().trim();

        if (nombre.isEmpty()) {
            edtNombreClienteDialog.setError("Ingrese el nombre del cliente");
            return;
        }

        // Crear nuevo cliente
        Cliente cliente = new Cliente(codigo, nombre, "A");

        // Guardar en Firebase
        clientesRef.child(codigo).setValue(cliente)
                .addOnSuccessListener(aVoid -> {
                    if (listener != null) {
                        listener.onClienteGuardado();
                    }
                    dismiss();
                })
                .addOnFailureListener(e -> {
                    // Manejar error
                });
    }
}