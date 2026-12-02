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

public class Userlogin extends AppCompatActivity {

    EditText email, password;
    Button login;
    TextView signup, forgot;
    FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_userlogin);

        email = findViewById(R.id.etEmail);
        password = findViewById(R.id.etPassword);
        login = findViewById(R.id.btnLogin);
        signup = findViewById(R.id.tvSignup);
        forgot = findViewById(R.id.tvForgot);

        auth = FirebaseAuth.getInstance();

        login.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                String emailText = email.getText().toString().trim();
                String passwordText = password.getText().toString();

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

                if (passwordText.isEmpty()) {
                    password.setError("Enter Password");
                    password.requestFocus();
                    return;
                }

                if (passwordText.length() < 6) {
                    password.setError("Password must be at least 6 characters");
                    password.requestFocus();
                    return;
                }

                login.setEnabled(false);

                auth.signInWithEmailAndPassword(emailText, passwordText)
                        .addOnCompleteListener(task -> {

                            login.setEnabled(true);

                            if (task.isSuccessful()) {

                                Toast.makeText(
                                        Userlogin.this,
                                        "Login Successful",
                                        Toast.LENGTH_SHORT
                                ).show();

                                Intent intent = new Intent(Userlogin.this, battery_help.class);
                                startActivity(intent);
                                finish();

                            } else {

                                Toast.makeText(
                                        Userlogin.this,
                                        "Login Failed: " + task.getException().getMessage(),
                                        Toast.LENGTH_LONG
                                ).show();
                            }
                        });
            }
        });

        signup.setOnClickListener(v -> {
            Intent intent = new Intent(Userlogin.this, signup.class);
            startActivity(intent);
        });

        forgot.setOnClickListener(v -> {
            Intent intent = new Intent(Userlogin.this, forget_password.class);
            startActivity(intent);
        });
    }
}
