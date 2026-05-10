package com.speedcalc.ai.activities;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.speedcalc.ai.R;
import com.speedcalc.ai.adapters.QuestionReviewAdapter;
import com.speedcalc.ai.database.AppDatabase;
import com.speedcalc.ai.database.Attempt;
import com.speedcalc.ai.database.AttemptQuestion;

import java.util.List;

/**
 * Opens a saved Attempt from history and lists every question with color-coded status.
 */
public class AttemptReviewActivity extends AppCompatActivity {

    public static final String EXTRA_ATTEMPT_ID = "attempt_id";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_attempt_review);

        int attemptId = getIntent().getIntExtra(EXTRA_ATTEMPT_ID, -1);
        if (attemptId <= 0) { finish(); return; }

        findViewById(R.id.btnReviewBack).setOnClickListener(v -> finish());
        TextView title = findViewById(R.id.tvReviewTitle);
        RecyclerView rv = findViewById(R.id.rvReview);
        rv.setLayoutManager(new LinearLayoutManager(this));

        new Thread(() -> {
            AppDatabase db = AppDatabase.get(this);
            Attempt attempt = db.attemptDao().getById(attemptId);
            List<AttemptQuestion> questions =
                    db.attemptQuestionDao().getForAttempt(attemptId);

            runOnUiThread(() -> {
                if (attempt != null) title.setText(attempt.moduleName + " review");
                rv.setAdapter(new QuestionReviewAdapter(questions));
            });
        }).start();
    }
}
