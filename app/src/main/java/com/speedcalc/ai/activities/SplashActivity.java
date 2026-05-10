package com.speedcalc.ai.activities;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

import com.speedcalc.ai.R;
import com.speedcalc.ai.utils.SessionManager;

/**
 * Entry screen. Routes to {@link LoginActivity} or {@link MainActivity}
 * based on local session state.
 */
public class SplashActivity extends AppCompatActivity {

    private static final long SPLASH_DELAY_MS = 1200L;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        new Handler(Looper.getMainLooper()).postDelayed(this::routeNext, SPLASH_DELAY_MS);
    }

    private void routeNext() {
        SessionManager session = new SessionManager(this);
        Intent next = new Intent(this,
                session.isLoggedIn() ? MainActivity.class : LoginActivity.class);
        startActivity(next);
        finish();
    }
}
