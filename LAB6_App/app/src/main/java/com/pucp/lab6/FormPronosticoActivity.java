package com.pucp.lab6;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;

public class FormPronosticoActivity extends AppCompatActivity {

    private TextInputEditText etTeamA;
    private TextInputEditText etTeamB;
    private TextInputEditText etDate;
    private TextInputEditText etGoalsA;
    private TextInputEditText etGoalsB;
    private LinearLayout layoutStatus;
    private Spinner spinnerStatus;
    private TextView txtLockedWarning;
    private Button btnSave;
    private Button btnDelete;
    private TextView txtFormTitle;

    private FirebaseFirestore db;
    private FirebaseAuth auth;

    private Pronostico pronosticoEdit;
    private boolean isEditMode = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_form_pronostico);

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        txtFormTitle = findViewById(R.id.txtFormTitle);
        etTeamA = findViewById(R.id.etTeamA);
        etTeamB = findViewById(R.id.etTeamB);
        etDate = findViewById(R.id.etDate);
        etGoalsA = findViewById(R.id.etGoalsA);
        etGoalsB = findViewById(R.id.etGoalsB);
        layoutStatus = findViewById(R.id.layoutStatus);
        spinnerStatus = findViewById(R.id.spinnerStatus);
        txtLockedWarning = findViewById(R.id.txtLockedWarning);
        btnSave = findViewById(R.id.btnSave);
        btnDelete = findViewById(R.id.btnDelete);

        // Configure Date Picker
        etDate.setOnClickListener(v -> showDatePicker());

        // Configure Spinner Options for Status
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, new String[]{"Pendiente", "Acertado", "Fallado"});
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerStatus.setAdapter(adapter);

        // Check if editing
        if (getIntent().hasExtra("pronostico")) {
            pronosticoEdit = (Pronostico) getIntent().getSerializableExtra("pronostico");
            isEditMode = true;
            setupEditMode();
        }

        btnSave.setOnClickListener(v -> savePronostico());
        btnDelete.setOnClickListener(v -> confirmDelete());
    }

    private void showDatePicker() {
        final Calendar c = Calendar.getInstance();
        int year = c.get(Calendar.YEAR);
        int month = c.get(Calendar.MONTH);
        int day = c.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(this,
                (view, year1, monthOfYear, dayOfMonth) -> {
                    String formattedDate = year1 + "-" + String.format("%02d", (monthOfYear + 1)) + "-" + String.format("%02d", dayOfMonth);
                    etDate.setText(formattedDate);
                }, year, month, day);
        datePickerDialog.show();
    }

    private void setupEditMode() {
        txtFormTitle.setText("Editar Pronóstico");
        etTeamA.setText(pronosticoEdit.getSeleccionA());
        etTeamB.setText(pronosticoEdit.getSeleccionB());
        etDate.setText(pronosticoEdit.getFechaPartido());
        etGoalsA.setText(String.valueOf(pronosticoEdit.getGolesA()));
        etGoalsB.setText(String.valueOf(pronosticoEdit.getGolesB()));

        layoutStatus.setVisibility(View.VISIBLE);
        
        // Set Spinner to original value
        String originalStatus = pronosticoEdit.getEstado();
        if ("Acertado".equalsIgnoreCase(originalStatus)) {
            spinnerStatus.setSelection(1);
        } else if ("Fallado".equalsIgnoreCase(originalStatus)) {
            spinnerStatus.setSelection(2);
        } else {
            spinnerStatus.setSelection(0);
        }

        // Lock if state is Acertado or Fallado
        if (!"Pendiente".equalsIgnoreCase(originalStatus)) {
            etTeamA.setEnabled(false);
            etTeamB.setEnabled(false);
            etDate.setEnabled(false);
            etGoalsA.setEnabled(false);
            etGoalsB.setEnabled(false);
            spinnerStatus.setEnabled(false);
            
            btnSave.setVisibility(View.GONE);
            btnDelete.setVisibility(View.GONE);
            txtLockedWarning.setVisibility(View.VISIBLE);
        } else {
            btnDelete.setVisibility(View.VISIBLE);
        }
    }

    private void savePronostico() {
        String teamA = etTeamA.getText().toString().trim();
        String teamB = etTeamB.getText().toString().trim();
        String dateStr = etDate.getText().toString().trim();
        String goalsAStr = etGoalsA.getText().toString().trim();
        String goalsBStr = etGoalsB.getText().toString().trim();

        if (teamA.isEmpty() || teamB.isEmpty() || dateStr.isEmpty() || goalsAStr.isEmpty() || goalsBStr.isEmpty()) {
            Toast.makeText(this, "Por favor, complete todos los campos.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (teamA.equalsIgnoreCase(teamB)) {
            Toast.makeText(this, "Las selecciones A y B no pueden ser iguales.", Toast.LENGTH_SHORT).show();
            return;
        }

        int goalsA = Integer.parseInt(goalsAStr);
        int goalsB = Integer.parseInt(goalsBStr);
        String userId = auth.getCurrentUser().getUid();

        Map<String, Object> data = new HashMap<>();
        data.put("seleccionA", teamA);
        data.put("seleccionB", teamB);
        data.put("fechaPartido", dateStr);
        data.put("golesA", goalsA);
        data.put("golesB", goalsB);
        data.put("userId", userId);

        if (isEditMode) {
            String selectedStatus = spinnerStatus.getSelectedItem().toString();
            data.put("estado", selectedStatus);

            db.collection("pronosticos")
                    .document(pronosticoEdit.getId())
                    .update(data)
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(this, "Pronóstico actualizado correctamente", Toast.LENGTH_SHORT).show();
                        finish();
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(this, "Error al actualizar el pronóstico", Toast.LENGTH_SHORT).show();
                    });
        } else {
            data.put("estado", "Pendiente"); // Initial status is always Pendiente

            db.collection("pronosticos")
                    .add(data)
                    .addOnSuccessListener(documentReference -> {
                        Toast.makeText(this, "Pronóstico registrado correctamente", Toast.LENGTH_SHORT).show();
                        finish();
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(this, "Error al guardar el pronóstico", Toast.LENGTH_SHORT).show();
                    });
        }
    }

    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setTitle("Eliminar Pronóstico")
                .setMessage("¿Estás seguro de que deseas eliminar este pronóstico permanentemente?")
                .setPositiveButton("Sí", (dialog, which) -> deletePronostico())
                .setNegativeButton("No", null)
                .show();
    }

    private void deletePronostico() {
        if (pronosticoEdit == null) return;
        db.collection("pronosticos")
                .document(pronosticoEdit.getId())
                .delete()
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Pronóstico eliminado correctamente", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Error al eliminar el pronóstico", Toast.LENGTH_SHORT).show();
                });
    }
}
