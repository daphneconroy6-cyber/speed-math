package com.speedcalc.ai.activities;

import android.os.Bundle;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.speedcalc.ai.R;
import com.speedcalc.ai.adapters.QuestionReviewAdapter;
import com.speedcalc.ai.database.AppDatabase;
import com.speedcalc.ai.database.Attempt;
import com.speedcalc.ai.database.AttemptQuestion;
import com.speedcalc.ai.models.MathQuestion;
import com.speedcalc.ai.models.PracticeConfig;
import com.speedcalc.ai.utils.Constants;
import com.speedcalc.ai.utils.DateUtils;
import com.speedcalc.ai.utils.ScoreCalculator;
import com.speedcalc.ai.utils.SessionManager;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Shown at the end of a practice session. Renders summary stats,
 * persists the Attempt + per-question rows to Room, and lets the user
 * scroll through a color-coded review of every question.
 */
public class ResultActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_result);

        PracticeConfig cfg =
                (PracticeConfig) getIntent().getSerializableExtra(PracticeConfig.EXTRA_KEY);
        @SuppressWarnings("unchecked")
        ArrayList<MathQuestion> questions = (ArrayList<MathQuestion>)
                getIntent().getSerializableExtra("questions");
        int correct = getIntent().getIntExtra("correct", 0);
        int wrong = getIntent().getIntExtra("wrong", 0);
        int skipped = getIntent().getIntExtra("skipped", 0);
        long durationMs = getIntent().getLongExtra("durationMillis", 0L);
        String sessionMode = getIntent().getStringExtra("session_mode");
        if (sessionMode == null) sessionMode = Constants.SESSION_PRACTICE;

        if (cfg == null || questions == null) { finish(); return; }

        int total = questions.size();
        double accuracy = ScoreCalculator.accuracy(correct, total);
        double score = ScoreCalculator.score(correct, wrong, skipped);

        // --- Render UI ---
        ((TextView) findViewById(R.id.tvResultModule)).setText(cfg.moduleName);
        ((TextView) findViewById(R.id.tvResultAccuracy))
                .setText(String.format(Locale.getDefault(), "%.0f%%", accuracy));
        ((TextView) findViewById(R.id.tvResultScore))
                .setText(String.format(Locale.getDefault(), "%+.1f", score));
        ((TextView) findViewById(R.id.tvResultCorrect)).setText(String.valueOf(correct));
        ((TextView) findViewById(R.id.tvResultWrong)).setText(String.valueOf(wrong));
        ((TextView) findViewById(R.id.tvResultSkipped)).setText(String.valueOf(skipped));
        ((TextView) findViewById(R.id.tvResultDuration))
                .setText("Duration: " + DateUtils.formatDuration(durationMs));
        ((ProgressBar) findViewById(R.id.progressAccuracy))
                .setProgress((int) Math.round(accuracy));

        RecyclerView rv = findViewById(R.id.rvResultReview);
        rv.setLayoutManager(new LinearLayoutManager(this));

        MaterialButton btnDone = findViewById(R.id.btnResultDone);
        btnDone.setOnClickListener(v -> finish());

        // --- Persist + fetch review rows ---
        final String mode = sessionMode;
        final double acc = accuracy;
        final double sc = score;
        new Thread(() -> {
            AppDatabase db = AppDatabase.get(this);

            Attempt attempt = new Attempt();
            SessionManager sm = new SessionManager(this);
            attempt.userId = sm.currentUser() != null ? sm.currentUser().getUid() : "local";
            attempt.moduleName = cfg.moduleName;
            attempt.mode = mode;
            attempt.difficulty = cfg.difficulty;
            attempt.totalQuestions = total;
            attempt.correctCount = correct;
            attempt.wrongCount = wrong;
            attempt.skippedCount = skipped;
            attempt.accuracy = acc;
            attempt.score = sc;
            attempt.durationMillis = durationMs;
            attempt.createdAt = System.currentTimeMillis();

            long id = db.attemptDao().insert(attempt);

            List<AttemptQuestion> rows = new ArrayList<>();
            for (MathQuestion q : questions) {
                AttemptQuestion aq = new AttemptQuestion();
                aq.attemptId = (int) id;
                aq.moduleName = q.getModuleName() != null
                        ? q.getModuleName() : cfg.moduleName;
                aq.questionText = q.getQuestionText();
                aq.correctAnswer = q.getCorrectAnswer();
                aq.userAnswer = q.getUserAnswer();
                aq.status = q.getStatus();
                aq.questionType = q.getQuestionType();
                aq.difficulty = q.getDifficulty();
                aq.timeTakenMillis = q.getTimeTakenMillis();
                rows.add(aq);
            }
            db.attemptQuestionDao().insertAll(rows);

            sm.addPoints(ScoreCalculator.pointsAwarded(sc));
            sm.bumpStreak();

            runOnUiThread(() -> rv.setAdapter(new QuestionReviewAdapter(rows)));
        }).start();
    }
}
