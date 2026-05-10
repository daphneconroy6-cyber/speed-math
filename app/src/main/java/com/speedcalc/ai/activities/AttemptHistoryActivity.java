package com.speedcalc.ai.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.speedcalc.ai.R;
import com.speedcalc.ai.adapters.AttemptHistoryAdapter;
import com.speedcalc.ai.database.AppDatabase;
import com.speedcalc.ai.database.Attempt;

import java.util.List;

public class AttemptHistoryActivity extends AppCompatActivity {

    private RecyclerView rv;
    private TextView tvEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_attempt_history);

        findViewById(R.id.btnHistBack).setOnClickListener(v -> finish());
        rv = findViewById(R.id.rvHistory);
        tvEmpty = findViewById(R.id.tvHistEmpty);
        rv.setLayoutManager(new LinearLayoutManager(this));
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadHistory();
    }

    private void loadHistory() {
        new Thread(() -> {
            List<Attempt> all = AppDatabase.get(this).attemptDao().getAll();
            runOnUiThread(() -> render(all));
        }).start();
    }

    private void render(List<Attempt> all) {
        if (all.isEmpty()) {
            tvEmpty.setVisibility(android.view.View.VISIBLE);
            rv.setVisibility(android.view.View.GONE);
            return;
        }
        tvEmpty.setVisibility(android.view.View.GONE);
        rv.setVisibility(android.view.View.VISIBLE);
        rv.setAdapter(new AttemptHistoryAdapter(all, attempt -> {
            Intent i = new Intent(this, AttemptReviewActivity.class);
            i.putExtra(AttemptReviewActivity.EXTRA_ATTEMPT_ID, attempt.attemptId);
            startActivity(i);
        }));
    }
}
