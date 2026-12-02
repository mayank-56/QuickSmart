package com.example.quicksmart;

import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import android.app.AlertDialog;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

public class battery_help extends AppCompatActivity {

    Spinner spVehicleType, spBatteryProblem;
    EditText etVehicleModel, etLocation;
    Button btnSubmitRequest;

    FirebaseFirestore db;
    FirebaseAuth auth;

    String[] technicianNames = {
            "Rahul Sharma",
            "Amit Patel",
            "Vikas Kumar"
    };

    String[] technicianContacts = {
            "9999999991",
            "9999999992",
            "9999999993"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_battery_help);

        spVehicleType = findViewById(R.id.spVehicleType);
        spBatteryProblem = findViewById(R.id.spBatteryProblem);
        etVehicleModel = findViewById(R.id.etVehicleModel);
        etLocation = findViewById(R.id.etLocation);
        btnSubmitRequest = findViewById(R.id.btnSubmitRequest);

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        String[] vehicleTypes = {
                "Select Vehicle Type", "Petrol", "Electric"
        };

        spVehicleType.setAdapter(createSpinnerAdapter(vehicleTypes));

        String[] problems = {
                "Select Battery Problem",
                "Battery Dead",
                "Vehicle Not Starting",
                "Battery Draining",
                "Other"
        };

        spBatteryProblem.setAdapter(createSpinnerAdapter(problems));

        btnSubmitRequest.setOnClickListener(v -> submitRequest());
    }

    private ArrayAdapter<String> createSpinnerAdapter(String[] items) {

        ArrayAdapter<String> adapter = new ArrayAdapter<String>(
                this, android.R.layout.simple_spinner_item, items) {

            @NonNull
            @Override
            public View getView(int position, @Nullable View convertView,
                                @NonNull ViewGroup parent) {

                TextView textView = (TextView) super.getView(position, convertView, parent);
                textView.setTextColor(0xFF10234F);
                textView.setTextSize(15);
                textView.setGravity(Gravity.CENTER_VERTICAL);

                return textView;
            }

            @NonNull
            @Override
            public View getDropDownView(int position, @Nullable View convertView,
                                        @NonNull ViewGroup parent) {

                TextView textView = (TextView) super.getDropDownView(position, convertView, parent);
                textView.setTextColor(0xFF10234F);
                textView.setTextSize(15);
                textView.setPadding(15, 15, 15, 15);

                return textView;
            }
        };

        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

        return adapter;
    }

    private void submitRequest() {

        String model = etVehicleModel.getText().toString().trim();
        String location = etLocation.getText().toString().trim();

        if (spVehicleType.getSelectedItemPosition() == 0) {
            Toast.makeText(this, "Select vehicle type", Toast.LENGTH_SHORT).show();
            return;
        }

        if (model.isEmpty()) {
            etVehicleModel.setError("Enter vehicle model");
            return;
        }

        if (spBatteryProblem.getSelectedItemPosition() == 0) {
            Toast.makeText(this, "Select battery problem", Toast.LENGTH_SHORT).show();
            return;
        }

        if (location.isEmpty()) {
            etLocation.setError("Enter your location");
            return;
        }

        FirebaseUser user = auth.getCurrentUser();

        if (user == null) {
            Toast.makeText(this, "Please login first", Toast.LENGTH_SHORT).show();
            return;
        }

        Map<String, Object> request = new HashMap<>();

        request.put("vehicleType", spVehicleType.getSelectedItem().toString());
        request.put("vehicleModel", model);
        request.put("batteryProblem", spBatteryProblem.getSelectedItem().toString());
        request.put("location", location);
        request.put("status", "Pending");
        request.put("userId", user.getUid());
        request.put("createdAt", FieldValue.serverTimestamp());

        btnSubmitRequest.setEnabled(false);

        db.collection("battery_help_requests")
                .add(request)
                .addOnSuccessListener(documentReference -> {

                    assignTechnician(documentReference.getId());

                })
                .addOnFailureListener(e -> {

                    btnSubmitRequest.setEnabled(true);

                    Toast.makeText(
                            battery_help.this,
                            "Failed to submit request: " + e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                });
    }

    private void assignTechnician(String requestId) {

        int index = new Random().nextInt(technicianNames.length);

        String technicianName = technicianNames[index];
        String technicianContact = technicianContacts[index];

        Map<String, Object> assignment = new HashMap<>();

        assignment.put("technicianName", technicianName);
        assignment.put("technicianContact", technicianContact);
        assignment.put("status", "Assigned");

        db.collection("battery_help_requests")
                .document(requestId)
                .update(assignment)
                .addOnSuccessListener(unused -> {

                    btnSubmitRequest.setEnabled(true);

                    new AlertDialog.Builder(battery_help.this)
                            .setTitle("Request Submitted Successfully")
                            .setMessage(
                                    "Technician Assigned!\n\n" +
                                            "Name: " + technicianName + "\n" +
                                            "Contact: " + technicianContact + "\n" +
                                            "Status: Assigned"
                            )
                            .setPositiveButton("OK", (dialog, which) -> {
                                etVehicleModel.setText("");
                                etLocation.setText("");
                                spVehicleType.setSelection(0);
                                spBatteryProblem.setSelection(0);
                            })
                            .show();
                })
                .addOnFailureListener(e -> {

                    btnSubmitRequest.setEnabled(true);

                    Toast.makeText(
                            battery_help.this,
                            "Request saved, but technician assignment failed: " + e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                });
    }
}
