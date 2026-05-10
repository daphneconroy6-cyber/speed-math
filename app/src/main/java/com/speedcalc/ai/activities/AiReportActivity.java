package com.speedcalc.ai.activities;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.speedcalc.ai.R;
import com.speedcalc.ai.database.AppDatabase;
import com.speedcalc.ai.database.Attempt;
import com.speedcalc.ai.database.AttemptQuestion;
import com.speedcalc.ai.models.UserStats;
import com.speedcalc.ai.utils.Constants;
import com.speedcalc.ai.utils.StatsCalculator;

import org.json.JSONObject;

import java.util.List;
import java.util.Locale;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

/**
 * Weekly AI performance report. Sends anonymized stats to the configured
 * backend (which then calls Grok). Falls back to a deterministic locally-generated
 * summary if the backend call fails or is not yet configured.
 */
public class AiReportActivity extends AppCompatActivity {

    private TextView tvBody, tvFocus, tvStrong, tvStatus;
    private final Handler main = new Handler(Looper.getMainLooper());
    private final OkHttpClient http = new OkHttpClient();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ai_report);

        findViewById(R.id.btnAiBack).setOnClickListener(v -> finish());

        tvBody = findViewById(R.id.tvAiReportBody);
        tvFocus = findViewById(R.id.tvAiFocus);
        tvStrong = findViewById(R.id.tvAiStrong);
        tvStatus = findViewById(R.id.tvAiStatus);

        MaterialButton btn = findViewById(R.id.btnGenerateAi);
        btn.setOnClickListener(v -> loadReport());

        loadReport();
    }

    private void loadReport() {
        tvStatus.setText("Crunching your stats...");
        new Thread(() -> {
            AppDatabase db = AppDatabase.get(this);
            List<Attempt> attempts = db.attemptDao().getAll();
            List<AttemptQuestion> qs = db.attemptQuestionDao().getAll();
            UserStats s = StatsCalculator.fromAttempts(attempts);
            StatsCalculator.enrichWithTopics(s, qs);

            main.post(() -> renderFallback(s));
            requestGrokReport(s);
        }).start();
    }

    private void renderFallback(UserStats s) {
        tvFocus.setText(s.weakTopic != null ? s.weakTopic : "-");
        tvStrong.setText(s.strongTopic != null ? s.strongTopic : "-");

        if (s.totalAttempts == 0) {
            tvBody.setText("Finish your first practice session to unlock a personalized report.");
            tvStatus.setText("");
            return;
        }

        String summary = String.format(Locale.getDefault(),
                "You completed %d attempts this period. Overall accuracy is %.1f%% "
                        + "with an average of %.1fs per question. %s %s",
                s.totalAttempts, s.accuracy, s.averageTimeSeconds,
                s.strongTopic != null
                        ? "You are strongest in " + s.strongTopic + "."
                        : "",
                s.weakTopic != null
                        ? "Focus on " + s.weakTopic + " with 15–20 practice questions daily."
                        : "");
        tvBody.setText(summary.trim());
    }

    private void requestGrokReport(UserStats s) {
        if (Constants.GROK_BACKEND_URL == null
                || Constants.GROK_BACKEND_URL.contains("example.com")) {
            main.post(() -> tvStatus.setText(
                    "Grok backend not configured — showing local summary."));
            return;
        }

        JSONObject payload = new JSONObject();
        try {
            payload.put("totalQuestions", s.totalQuestions);
            payload.put("correct", s.totalCorrect);
            payload.put("wrong", s.totalWrong);
            payload.put("skipped", s.totalSkipped);
            payload.put("accuracy", s.accuracy);
            payload.put("averageTime", s.averageTimeSeconds);
            payload.put("weakTopic", s.weakTopic == null ? "" : s.weakTopic);
            payload.put("strongTopic", s.strongTopic == null ? "" : s.strongTopic);
        } catch (Exception ignore) { /* JSONObject.put only throws for NaN */ }

        Request request = new Request.Builder()
                .url(Constants.GROK_BACKEND_URL)
                .post(RequestBody.create(
                        payload.toString(),
                        MediaType.parse("application/json")))
                .build();

        http.newCall(request).enqueue(new Callback() {
            @Override public void onFailure(Call call, java.io.IOException e) {
                main.post(() -> tvStatus.setText(
                        "Couldn't reach backend — showing local summary."));
            }

            @Override public void onResponse(Call call, Response response) {
                try (Response r = response) {
                    if (!r.isSuccessful() || r.body() == null) {
                        main.post(() -> tvStatus.setText(
                                "Backend returned " + r.code()));
                        return;
                    }
                    String bodyStr = r.body().string();
                    JSONObject json = new JSONObject(bodyStr);
                    String report = json.optString("report", bodyStr);
                    main.post(() -> {
                        tvBody.setText(report);
                        tvStatus.setText("");
                    });
                } catch (Exception e) {
                    main.post(() -> toast("Error parsing AI response"));
                }
            }
        });
    }

    private void toast(String s) { Toast.makeText(this, s, Toast.LENGTH_SHORT).show(); }
}
