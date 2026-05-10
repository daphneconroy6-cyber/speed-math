package com.speedcalc.ai.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.speedcalc.ai.R;
import com.speedcalc.ai.utils.SessionManager;

/**
 * Local-only registration. Persists the user via SharedPreferences.
 * Firebase Auth hook is marked TODO.
 */
public class RegisterActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        EditText etName = findViewById(R.id.etName);
        EditText etEmail = findViewById(R.id.etEmail);
        EditText etPassword = findViewById(R.id.etPassword);
        EditText etConfirm = findViewById(R.id.etConfirm);
        MaterialButton btnRegister = findViewById(R.id.btnRegister);
        TextView btnGoLogin = findViewById(R.id.btnGoToLogin);

        btnRegister.setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            String email = etEmail.getText().toString().trim();
            String password = etPassword.getText().toString();
            String confirm = etConfirm.getText().toString();

            if (name.isEmpty()) { toast("Enter your name"); return; }
            if (email.isEmpty() || !email.contains("@")) {
                toast("Enter a valid email"); return;
            }
            if (password.length() < 4) {
                toast("Password must be at least 4 characters"); return;
            }
            if (!password.equals(confirm)) {
                toast("Passwords don't match"); return;
            }

            // TODO: swap for FirebaseAuth.createUserWithEmailAndPassword once wired.
            new SessionManager(this).login(name, email);

            startActivity(new Intent(this, MainActivity.class));
            finishAffinity();
        });

        btnGoLogin.setOnClickListener(v -> finish());
    }

    private void toast(String s) { Toast.makeText(this, s, Toast.LENGTH_SHORT).show(); }
}
