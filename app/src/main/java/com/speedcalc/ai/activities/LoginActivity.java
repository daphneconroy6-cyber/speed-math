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
 * Local-only login using SharedPreferences. Firebase Auth hook is marked TODO.
 * Any non-empty email + 4+ char password will sign the user in.
 */
public class LoginActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        EditText etEmail = findViewById(R.id.etEmail);
        EditText etPassword = findViewById(R.id.etPassword);
        MaterialButton btnLogin = findViewById(R.id.btnLogin);
        TextView btnGoRegister = findViewById(R.id.btnGoToRegister);

        btnLogin.setOnClickListener(v -> {
            String email = etEmail.getText().toString().trim();
            String password = etPassword.getText().toString();
            if (email.isEmpty() || !email.contains("@")) {
                toast("Please enter a valid email"); return;
            }
            if (password.length() < 4) {
                toast("Password must be at least 4 characters"); return;
            }

            // TODO: swap for FirebaseAuth.signInWithEmailAndPassword once wired.
            String displayName = email.substring(0, email.indexOf('@'));
            new SessionManager(this).login(displayName, email);

            startActivity(new Intent(this, MainActivity.class));
            finishAffinity();
        });

        btnGoRegister.setOnClickListener(v ->
                startActivity(new Intent(this, RegisterActivity.class)));
    }

    private void toast(String s) { Toast.makeText(this, s, Toast.LENGTH_SHORT).show(); }
}
