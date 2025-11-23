// modules/departamentos/dialog/RegistroDepartamentoDialog.java
package com.example.appgestion.modules.departamentos.dialog;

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
import com.example.appgestion.modules.departamentos.model.Departamento;
import com.google.firebase.database.*;

public class RegistroDepartamentoDialog extends DialogFragment {
    private EditText edtCodigoDepartamentoDialog, edtNombreDepartamentoDialog;
    private OnDepartamentoGuardadoListener listener;
    private DatabaseReference departamentosRef;

    public interface OnDepartamentoGuardadoListener {
        void onDepartamentoGuardado();
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        if (context instanceof OnDepartamentoGuardadoListener) {
            listener = (OnDepartamentoGuardadoListener) context;
        }
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
        LayoutInflater inflater = requireActivity().getLayoutInflater();
        View view = inflater.inflate(R.layout.dialog_registro_departamento, null);

        // Inicializar Firebase
        departamentosRef = FirebaseDatabase.getInstance().getReference("departamentos");

        // Inicializar vistas
        edtCodigoDepartamentoDialog = view.findViewById(R.id.edtCodigoDepartamentoDialog);
        edtNombreDepartamentoDialog = view.findViewById(R.id.edtNombreDepartamentoDialog);

        // Generar código automático
        generarCodigoAutomatico();

        // Configurar botones
        view.findViewById(R.id.btnCancelarDepartamentoDialog).setOnClickListener(v -> dismiss());
        view.findViewById(R.id.btnGuardarDepartamentoDialog).setOnClickListener(v -> guardarDepartamento());

        builder.setView(view);
        return builder.create();
    }

    private void generarCodigoAutomatico() {
        departamentosRef.orderByKey().limitToLast(1).get().addOnCompleteListener(task -> {
            if (task.isSuccessful() && task.getResult().getChildren().iterator().hasNext()) {
                // Obtener el último código y incrementar
                String ultimoCodigo = task.getResult().getChildren().iterator().next().getKey();
                if (ultimoCodigo != null && ultimoCodigo.startsWith("DEP-")) {
                    try {
                        int numero = Integer.parseInt(ultimoCodigo.substring(4));
                        String nuevoCodigo = String.format("DEP-%05d", numero + 1);
                        edtCodigoDepartamentoDialog.setText(nuevoCodigo);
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
        edtCodigoDepartamentoDialog.setText("DEP-00001");
    }

    private void guardarDepartamento() {
        String codigo = edtCodigoDepartamentoDialog.getText().toString().trim();
        String nombre = edtNombreDepartamentoDialog.getText().toString().trim();

        if (nombre.isEmpty()) {
            edtNombreDepartamentoDialog.setError("Ingrese el nombre del departamento");
            return;
        }

        // Crear nuevo departamento
        Departamento departamento = new Departamento(codigo, nombre, "A");

        // Guardar en Firebase
        departamentosRef.child(codigo).setValue(departamento)
                .addOnSuccessListener(aVoid -> {
                    if (listener != null) {
                        listener.onDepartamentoGuardado();
                    }
                    dismiss();
                })
                .addOnFailureListener(e -> {
                    // Manejar error
                });
    }
}