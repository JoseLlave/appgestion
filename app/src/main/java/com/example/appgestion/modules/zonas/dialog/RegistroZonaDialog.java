// modules/zonas/dialog/RegistroZonaDialog.java
package com.example.appgestion.modules.zonas.dialog;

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
import com.example.appgestion.modules.zonas.model.Zona;
import com.google.firebase.database.*;

public class RegistroZonaDialog extends DialogFragment {
    private EditText edtCodigoZonaDialog, edtNombreZonaDialog;
    private OnZonaGuardadoListener listener;
    private DatabaseReference zonasRef;

    public interface OnZonaGuardadoListener {
        void onZonaGuardado();
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        if (context instanceof OnZonaGuardadoListener) {
            listener = (OnZonaGuardadoListener) context;
        }
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
        LayoutInflater inflater = requireActivity().getLayoutInflater();
        View view = inflater.inflate(R.layout.dialog_registro_zona, null);

        // Inicializar Firebase
        zonasRef = FirebaseDatabase.getInstance().getReference("zonas");

        // Inicializar vistas
        edtCodigoZonaDialog = view.findViewById(R.id.edtCodigoZonaDialog);
        edtNombreZonaDialog = view.findViewById(R.id.edtNombreZonaDialog);

        // Generar código automático
        generarCodigoAutomatico();

        // Configurar botones
        view.findViewById(R.id.btnCancelarZonaDialog).setOnClickListener(v -> dismiss());
        view.findViewById(R.id.btnGuardarZonaDialog).setOnClickListener(v -> guardarZona());

        builder.setView(view);
        return builder.create();
    }

    private void generarCodigoAutomatico() {
        zonasRef.orderByKey().limitToLast(1).get().addOnCompleteListener(task -> {
            if (task.isSuccessful() && task.getResult().getChildren().iterator().hasNext()) {
                // Obtener el último código y incrementar
                String ultimoCodigo = task.getResult().getChildren().iterator().next().getKey();
                if (ultimoCodigo != null && ultimoCodigo.startsWith("ZON-")) {
                    try {
                        int numero = Integer.parseInt(ultimoCodigo.substring(4));
                        String nuevoCodigo = String.format("ZON-%05d", numero + 1);
                        edtCodigoZonaDialog.setText(nuevoCodigo);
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
        edtCodigoZonaDialog.setText("ZON-00001");
    }

    private void guardarZona() {
        String codigo = edtCodigoZonaDialog.getText().toString().trim();
        String nombre = edtNombreZonaDialog.getText().toString().trim();

        if (nombre.isEmpty()) {
            edtNombreZonaDialog.setError("Ingrese el nombre de la zona");
            return;
        }

        // Crear nueva zona
        Zona zona = new Zona(codigo, nombre, "A");

        // Guardar en Firebase
        zonasRef.child(codigo).setValue(zona)
                .addOnSuccessListener(aVoid -> {
                    if (listener != null) {
                        listener.onZonaGuardado();
                    }
                    dismiss();
                })
                .addOnFailureListener(e -> {
                    // Manejar error
                });
    }
}