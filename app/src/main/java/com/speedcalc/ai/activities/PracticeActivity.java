package com.speedcalc.ai.activities;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.TypedValue;
import android.view.Gravity;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.switchmaterial.SwitchMaterial;
import com.speedcalc.ai.R;
import com.speedcalc.ai.generators.GeneratorFactory;
import com.speedcalc.ai.generators.QuestionGenerator;
import com.speedcalc.ai.models.MathQuestion;
import com.speedcalc.ai.models.PracticeConfig;
import com.speedcalc.ai.utils.Constants;
import com.speedcalc.ai.utils.TimerManager;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Core practice screen: shows one question at a time, tracks correct/wrong/skipped,
 * runs a session timer, and writes results to {@link ResultActivity} when finished.
 */
public class PracticeActivity extends AppCompatActivity {

    private PracticeConfig config;
    private String sessionMode = Constants.SESSION_PRACTICE;

    private QuestionGenerator generator;
    private final List<MathQuestion> questions = new ArrayList<>();
    private int currentIndex;

    private int correctCount, wrongCount, skippedCount;
    private final StringBuilder typedAnswer = new StringBuilder();

    private long questionStartMillis;

    // UI refs
    private TextView tvModule, tvProgress, tvTimer, tvCorrect, tvWrong, tvSkipped;
    private TextView tvQuestion, tvAnswer;
    private LinearLayout keypad, mcqContainer;
    private SwitchMaterial switchAutoSubmit;
    private MaterialButton btnSkip;

    private final TimerManager timer = new TimerManager();
    private final Handler handler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_practice);

        config = (PracticeConfig) getIntent().getSerializableExtra(PracticeConfig.EXTRA_KEY);
        if (config == null) { finish(); return; }
        String mode = getIntent().getStringExtra("session_mode");
        if (mode != null) sessionMode = mode;

        bindViews();
        setupToolbar();

        generator = GeneratorFactory.forModule(config.moduleId);

        timer.setListener(elapsed -> tvTimer.setText(TimerManager.formatElapsed(elapsed)));
        timer.start();

        buildKeypad();
        showQuestion(0);
    }

    private void bindViews() {
        tvModule = findViewById(R.id.tvPracModule);
        tvProgress = findViewById(R.id.tvPracProgress);
        tvTimer = findViewById(R.id.tvPracTimer);
        tvCorrect = findViewById(R.id.tvPracCorrect);
        tvWrong = findViewById(R.id.tvPracWrong);
        tvSkipped = findViewById(R.id.tvPracSkipped);
        tvQuestion = findViewById(R.id.tvPracQuestion);
        tvAnswer = findViewById(R.id.tvPracAnswer);
        keypad = findViewById(R.id.keypadContainer);
        mcqContainer = findViewById(R.id.mcqContainer);
        switchAutoSubmit = findViewById(R.id.switchAutoSubmit);
        btnSkip = findViewById(R.id.btnPracSkip);
    }

    private void setupToolbar() {
        tvModule.setText(config.moduleName);
        updateCounters();
        findViewById(R.id.btnPracBack).setOnClickListener(v -> confirmExit());
        btnSkip.setOnClickListener(v -> onSkip());
    }

    private void updateCounters() {
        tvCorrect.setText("\u2713 " + correctCount);
        tvWrong.setText("\u2717 " + wrongCount);
        tvSkipped.setText("\u27F8 " + skippedCount);
        tvProgress.setText(String.format(Locale.getDefault(),
                "Question %d of %d", currentIndex + 1, config.totalQuestions));
    }

    // --- Question lifecycle ---

    private void showQuestion(int index) {
        if (index >= config.totalQuestions) { finishSession(); return; }
        currentIndex = index;

        MathQuestion q;
        if (index < questions.size()) {
            q = questions.get(index);
        } else {
            q = generator.generateQuestion(
                    config.fromRange, config.toRange,
                    config.numbersInQuestion, config.difficulty, config.questionType);
            questions.add(q);
        }

        typedAnswer.setLength(0);
        tvAnswer.setText("");
        tvQuestion.setText(q.getQuestionText());
        questionStartMillis = System.currentTimeMillis();

        updateCounters();

        boolean mcq = Constants.TYPE_MULTIPLE_CHOICE.equals(q.getQuestionType())
                && q.getOptions() != null && q.getOptions().length == 4;
        keypad.setVisibility(mcq ? LinearLayout.GONE : LinearLayout.VISIBLE);
        mcqContainer.setVisibility(mcq ? LinearLayout.VISIBLE : LinearLayout.GONE);
        tvAnswer.setVisibility(mcq ? LinearLayout.GONE : LinearLayout.VISIBLE);

        if (mcq) renderMcq(q.getOptions());
    }

    private void renderMcq(String[] options) {
        mcqContainer.removeAllViews();
        LinearLayout rowTop = new LinearLayout(this);
        rowTop.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout rowBot = new LinearLayout(this);
        rowBot.setOrientation(LinearLayout.HORIZONTAL);

        for (int i = 0; i < 4; i++) {
            final String opt = options[i];
            TextView tv = new TextView(this);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
            int m = dp(6);
            lp.setMargins(m, m, m, m);
            tv.setLayoutParams(lp);
            tv.setBackgroundResource(R.drawable.bg_mcq_option);
            tv.setGravity(Gravity.CENTER);
            int p = dp(18);
            tv.setPadding(p, p, p, p);
            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
            tv.setTextColor(getColor(R.color.text_white));
            tv.setText(opt);
            tv.setOnClickListener(v -> submitAnswer(opt));
            if (i < 2) rowTop.addView(tv);
            else rowBot.addView(tv);
        }
        mcqContainer.addView(rowTop);
        mcqContainer.addView(rowBot);
    }

    // --- Keypad ---

    private void buildKeypad() {
        keypad.removeAllViews();
        String[][] layout = {
                { "7", "8", "9" },
                { "4", "5", "6" },
                { "1", "2", "3" },
                { "-", "0", "DEL" }
        };
        for (String[] row : layout) {
            LinearLayout rowView = new LinearLayout(this);
            rowView.setOrientation(LinearLayout.HORIZONTAL);
            for (String key : row) rowView.addView(makeKey(key));
            keypad.addView(rowView);
        }
        // Submit row
        LinearLayout submitRow = new LinearLayout(this);
        submitRow.setOrientation(LinearLayout.HORIZONTAL);
        TextView submit = new TextView(this);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        int m = dp(4);
        lp.setMargins(m, m, m, m);
        submit.setLayoutParams(lp);
        submit.setBackgroundResource(R.drawable.bg_keypad_submit);
        submit.setGravity(Gravity.CENTER);
        int p = dp(16);
        submit.setPadding(p, p, p, p);
        submit.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        submit.setTextColor(getColor(R.color.white));
        submit.setText(getString(R.string.submit));
        submit.setOnClickListener(v -> onDirectSubmit());
        submitRow.addView(submit);
        keypad.addView(submitRow);
    }

    private TextView makeKey(String key) {
        TextView tv = new TextView(this);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        int m = dp(4);
        lp.setMargins(m, m, m, m);
        tv.setLayoutParams(lp);
        tv.setBackgroundResource(R.drawable.bg_keypad_key);
        tv.setGravity(Gravity.CENTER);
        int p = dp(18);
        tv.setPadding(p, p, p, p);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22);
        tv.setTextColor(getColor(R.color.text_white));
        if ("DEL".equals(key)) {
            tv.setText("\u232B");
            tv.setOnClickListener(v -> {
                if (typedAnswer.length() > 0) {
                    typedAnswer.setLength(typedAnswer.length() - 1);
                    tvAnswer.setText(typedAnswer);
                }
            });
        } else {
            tv.setText(key);
            tv.setOnClickListener(v -> appendKey(key));
        }
        return tv;
    }

    private void appendKey(String key) {
        if ("-".equals(key)) {
            // Only allow at position 0
            if (typedAnswer.length() == 0) typedAnswer.append('-');
        } else {
            typedAnswer.append(key);
        }
        tvAnswer.setText(typedAnswer);

        if (switchAutoSubmit.isChecked()) {
            MathQuestion q = questions.get(currentIndex);
            String target = q.getCorrectAnswer();
            if (typedAnswer.toString().equals(target)) {
                handler.postDelayed(this::onDirectSubmit, 100L);
            }
        }
    }

    private void onDirectSubmit() {
        if (typedAnswer.length() == 0) return;
        submitAnswer(typedAnswer.toString());
    }

    // --- Answer handling ---

    private void submitAnswer(String userAnswer) {
        MathQuestion q = questions.get(currentIndex);
        q.setUserAnswer(userAnswer);
        q.setTimeTakenMillis(System.currentTimeMillis() - questionStartMillis);

        boolean correct = userAnswer.trim().equals(q.getCorrectAnswer().trim());
        q.setCorrect(correct);
        q.setSkipped(false);

        if (correct) correctCount++; else wrongCount++;
        updateCounters();

        handler.postDelayed(() -> showQuestion(currentIndex + 1),
                Constants.AUTO_SUBMIT_DELAY_MS / 3);
    }

    private void onSkip() {
        MathQuestion q = questions.get(currentIndex);
        q.setTimeTakenMillis(System.currentTimeMillis() - questionStartMillis);
        q.setSkipped(true);
        q.setUserAnswer(null);
        skippedCount++;
        updateCounters();
        showQuestion(currentIndex + 1);
    }

    private void finishSession() {
        timer.pause();
        long durationMs = timer.getElapsed();

        Intent i = new Intent(this, ResultActivity.class);
        i.putExtra(PracticeConfig.EXTRA_KEY, config);
        i.putExtra("session_mode", sessionMode);
        i.putExtra("questions", new java.util.ArrayList<>(questions));
        i.putExtra("correct", correctCount);
        i.putExtra("wrong", wrongCount);
        i.putExtra("skipped", skippedCount);
        i.putExtra("durationMillis", durationMs);
        startActivity(i);
        finish();
    }

    private void confirmExit() {
        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Leave session?")
                .setMessage("Your progress will be discarded.")
                .setPositiveButton("Leave", (d, w) -> finish())
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    @Override
    public void onBackPressed() { confirmExit(); }

    @Override
    protected void onPause() { super.onPause(); timer.pause(); }

    @Override
    protected void onResume() { super.onResume(); timer.start(); }

    private int dp(int dp) {
        return (int) (dp * getResources().getDisplayMetrics().density);
    }
}
