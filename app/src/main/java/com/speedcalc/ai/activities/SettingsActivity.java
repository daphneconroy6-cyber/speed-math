package com.speedcalc.ai.activities;

import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.speedcalc.ai.R;
import com.speedcalc.ai.database.AppDatabase;

public class SettingsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        findViewById(R.id.btnSettingsBack).setOnClickListener(v -> finish());

        TextView tvVersion = findViewById(R.id.tvVersion);
        tvVersion.setText(String.format("%s · v%s", getString(R.string.app_name), versionName()));

        findViewById(R.id.tvReportProblem).setOnClickListener(v ->
                Toast.makeText(this,
                        "Thanks — please email support@example.com",
                        Toast.LENGTH_LONG).show());

        findViewById(R.id.tvClearHistory).setOnClickListener(v -> confirmClear());
    }

    private void confirmClear() {
        new AlertDialog.Builder(this)
                .setTitle("Clear local history?")
                .setMessage("This deletes every stored attempt on this device.")
                .setPositiveButton("Clear", (d, w) -> clearHistory())
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private void clearHistory() {
        new Thread(() -> {
            AppDatabase db = AppDatabase.get(this);
            db.attemptQuestionDao().clear();
            db.attemptDao().clear();
            runOnUiThread(() -> Toast.makeText(this,
                    "History cleared", Toast.LENGTH_SHORT).show());
        }).start();
    }

    private String versionName() {
        try {
            PackageInfo info = getPackageManager().getPackageInfo(getPackageName(), 0);
            return info.versionName;
        } catch (PackageManager.NameNotFoundException e) {
            return "1.0";
        }
    }
}
