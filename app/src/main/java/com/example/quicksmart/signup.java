package com.example.quicksmart;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class signup extends AppCompatActivity {

    EditText name, contact, email, password, confirmPassword;
    Button signupButton;
    TextView login;

    FirebaseAuth auth;
    FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        name = findViewById(R.id.etName);
        contact = findViewById(R.id.etContact);
        email = findViewById(R.id.etEmail);
        password = findViewById(R.id.etPassword);
        confirmPassword = findViewById(R.id.etConfirmPassword);

        signupButton = findViewById(R.id.btnSignup);
        login = findViewById(R.id.tvLogin);

        signupButton.setOnClickListener(v -> {

            String nameText = name.getText().toString().trim();
            String contactText = contact.getText().toString().trim();
            String emailText = email.getText().toString().trim();
            String passwordText = password.getText().toString();
            String confirmPasswordText = confirmPassword.getText().toString();

            if (nameText.isEmpty()) {
                name.setError("Enter Name");
                name.requestFocus();
                return;
            }

            if (!contactText.matches("[0-9]{10}")) {
                contact.setError("Enter Valid 10 Digit Number");
                contact.requestFocus();
                return;
            }

            if (!Patterns.EMAIL_ADDRESS.matcher(emailText).matches()) {
                email.setError("Enter Valid Email");
                email.requestFocus();
                return;
            }

            if (passwordText.length() < 6) {
                password.setError("Password must be at least 6 characters");
                password.requestFocus();
                return;
            }

            if (!confirmPasswordText.equals(passwordText)) {
                confirmPassword.setError("Passwords do not match");
                confirmPassword.requestFocus();
                return;
            }

            signupButton.setEnabled(false);

            auth.createUserWithEmailAndPassword(emailText, passwordText)
                    .addOnCompleteListener(task -> {

                        if (task.isSuccessful()) {

                            String userId = auth.getCurrentUser().getUid();

                            Map<String, Object> user = new HashMap<>();
                            user.put("name", nameText);
                            user.put("email", emailText);
                            user.put("contact", contactText);

                            db.collection("users")
                                    .document(userId)
                                    .set(user)
                                    .addOnCompleteListener(saveTask -> {

                                        signupButton.setEnabled(true);

                                        if (saveTask.isSuccessful()) {

                                            Toast.makeText(
                                                    signup.this,
                                                    "Signup Successful",
                                                    Toast.LENGTH_SHORT
                                            ).show();

                                            Intent intent = new Intent(
                                                    signup.this,
                                                    Userlogin.class
                                            );

                                            startActivity(intent);
                                            finish();

                                        } else {

                                            Toast.makeText(
                                                    signup.this,
                                                    "Account created, but details could not be saved: "
                                                            + saveTask.getException().getMessage(),
                                                    Toast.LENGTH_LONG
                                            ).show();
                                        }
                                    });

                        } else {

                            signupButton.setEnabled(true);

                            Toast.makeText(
                                    signup.this,
                                    "Signup Failed: " + task.getException().getMessage(),
                                    Toast.LENGTH_LONG
                            ).show();
                        }
                    });
        });

        login.setOnClickListener(v -> {
            Intent intent = new Intent(signup.this, Userlogin.class);
            startActivity(intent);
        });
    }
}
