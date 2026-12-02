package com.example.quicksmart;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;

import java.util.HashMap;
import java.util.Map;

public class profile extends AppCompatActivity {

    EditText etName, etEmail, etContact;
    Button btnSave;
    TextView tvBack;

    FirebaseAuth auth;
    FirebaseFirestore db;

    String userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        etName = findViewById(R.id.etProfileName);
        etEmail = findViewById(R.id.etProfileEmail);
        etContact = findViewById(R.id.etProfileContact);
        btnSave = findViewById(R.id.btnSaveProfile);
        tvBack = findViewById(R.id.tvBack);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        FirebaseUser user = auth.getCurrentUser();

        if (user == null) {
            Toast.makeText(this, "Please login first",
                    Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        userId = user.getUid();

        etEmail.setText(user.getEmail());
        etEmail.setEnabled(false);

        loadProfile();

        btnSave.setOnClickListener(v -> updateProfile());
        tvBack.setOnClickListener(v -> finish());
    }

    private void loadProfile() {
        db.collection("users")
                .document(userId)
                .get()
                .addOnSuccessListener(document -> {
                    if (document.exists()) {
                        String name = document.getString("name");
                        String contact = document.getString("contact");

                        etName.setText(name != null ? name : "");
                        etContact.setText(contact != null ? contact : "");
                    }
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this,
                                "Failed to load: " + e.getMessage(),
                                Toast.LENGTH_LONG).show());
    }

    private void updateProfile() {

        String name = etName.getText().toString().trim();
        String contact = etContact.getText().toString().trim();

        if (name.isEmpty()) {
            etName.setError("Enter your name");
            etName.requestFocus();
            return;
        }

        if (!contact.matches("[0-9]{10}")) {
            etContact.setError("Enter a valid 10-digit number");
            etContact.requestFocus();
            return;
        }

        FirebaseUser user = auth.getCurrentUser();

        if (user == null) {
            Toast.makeText(this, "Please login again",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        btnSave.setEnabled(false);

        Map<String, Object> updates = new HashMap<>();
        updates.put("name", name);
        updates.put("contact", contact);
        updates.put("email", user.getEmail());

        db.collection("users")
                .document(userId)
                .set(updates, SetOptions.merge())
                .addOnSuccessListener(unused -> {
                    btnSave.setEnabled(true);

                    Toast.makeText(this,
                            "Profile updated successfully",
                            Toast.LENGTH_SHORT).show();

                    loadProfile();
                })
                .addOnFailureListener(e -> {
                    btnSave.setEnabled(true);

                    Toast.makeText(this,
                            "Update failed: " + e.getMessage(),
                            Toast.LENGTH_LONG).show();
                });
    }
}
