package com.example.quicksmart;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class forget_password extends AppCompatActivity {

    EditText email, oldPassword, newPassword, reEnterPassword;
    Button resetPassword;
    TextView backToLogin;

    FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forget_password);

        auth = FirebaseAuth.getInstance();

        email = findViewById(R.id.email);
        oldPassword = findViewById(R.id.oldPassword);
        newPassword = findViewById(R.id.newPassword);
        reEnterPassword = findViewById(R.id.reEnterPassword);

        resetPassword = findViewById(R.id.resetPassword);
        backToLogin = findViewById(R.id.tvBackToLogin);

        resetPassword.setOnClickListener(v -> {

            String emailText = email.getText().toString().trim();
            String oldPasswordText = oldPassword.getText().toString();
            String newPasswordText = newPassword.getText().toString();
            String confirmPasswordText = reEnterPassword.getText().toString();

            if (emailText.isEmpty()) {
                email.setError("Enter Email");
                email.requestFocus();
                return;
            }

            if (!Patterns.EMAIL_ADDRESS.matcher(emailText).matches()) {
                email.setError("Enter Valid Email");
                email.requestFocus();
                return;
            }

            if (oldPasswordText.isEmpty()) {
                oldPassword.setError("Enter Old Password");
                oldPassword.requestFocus();
                return;
            }

            if (newPasswordText.length() < 6) {
                newPassword.setError("Password must be at least 6 characters");
                newPassword.requestFocus();
                return;
            }

            if (!newPasswordText.equals(confirmPasswordText)) {
                reEnterPassword.setError("Passwords do not match");
                reEnterPassword.requestFocus();
                return;
            }

            if (oldPasswordText.equals(newPasswordText)) {
                newPassword.setError("New password must be different");
                newPassword.requestFocus();
                return;
            }

            resetPassword.setEnabled(false);

            auth.signInWithEmailAndPassword(emailText, oldPasswordText)
                    .addOnCompleteListener(task -> {

                        if (!task.isSuccessful()) {
                            resetPassword.setEnabled(true);

                            Toast.makeText(
                                    forget_password.this,
                                    "Incorrect email or old password",
                                    Toast.LENGTH_LONG
                            ).show();

                            return;
                        }

                        FirebaseUser user = auth.getCurrentUser();

                        if (user == null) {
                            resetPassword.setEnabled(true);
                            Toast.makeText(
                                    forget_password.this,
                                    "Unable to verify account",
                                    Toast.LENGTH_LONG
                            ).show();
                            return;
                        }

                        user.updatePassword(newPasswordText)
                                .addOnCompleteListener(updateTask -> {

                                    resetPassword.setEnabled(true);

                                    if (updateTask.isSuccessful()) {

                                        auth.signOut();

                                        Toast.makeText(
                                                forget_password.this,
                                                "Password changed successfully. Please login again.",
                                                Toast.LENGTH_LONG
                                        ).show();

                                        Intent intent = new Intent(
                                                forget_password.this,
                                                Userlogin.class
                                        );

                                        startActivity(intent);
                                        finish();

                                    } else {

                                        String error = updateTask.getException() != null
                                                ? updateTask.getException().getMessage()
                                                : "Unable to change password";

                                        Toast.makeText(
                                                forget_password.this,
                                                error,
                                                Toast.LENGTH_LONG
                                        ).show();
                                    }
                                });
                    });
        });

        backToLogin.setOnClickListener(v -> {
            Intent intent = new Intent(
                    forget_password.this,
                    Userlogin.class
            );

            startActivity(intent);
            finish();
        });
    }
}
