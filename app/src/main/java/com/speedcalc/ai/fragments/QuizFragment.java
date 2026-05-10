package com.speedcalc.ai.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.speedcalc.ai.R;
import com.speedcalc.ai.activities.PracticeActivity;
import com.speedcalc.ai.database.AppDatabase;
import com.speedcalc.ai.models.PracticeConfig;
import com.speedcalc.ai.utils.Constants;

public class QuizFragment extends Fragment {

    private TextView tvErrorCount;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_quiz, container, false);

        tvErrorCount = v.findViewById(R.id.tvErrorCount);

        v.findViewById(R.id.cardDailyQuiz).setOnClickListener(x ->
                launch(buildConfig(Constants.MODULE_WORKOUT, "Daily Quiz",
                        Constants.SESSION_QUIZ, 20)));

        v.findViewById(R.id.cardWorkout).setOnClickListener(x ->
                launch(buildConfig(Constants.MODULE_WORKOUT, Constants.MODULE_WORKOUT,
                        Constants.SESSION_WORKOUT, 15)));

        v.findViewById(R.id.cardErrorPractice).setOnClickListener(x ->
                toast("Error Practice: review failed questions from History"));

        v.findViewById(R.id.card1v1).setOnClickListener(x ->
                toast("1V1 Arena — coming soon"));

        return v;
    }

    @Override
    public void onResume() {
        super.onResume();
        refreshErrorCount();
    }

    private void refreshErrorCount() {
        if (tvErrorCount == null) return;
        new Thread(() -> {
            int count = AppDatabase.get(requireContext()).attemptQuestionDao()
                    .getByStatus(Constants.STATUS_WRONG, 500).size();
            requireActivity().runOnUiThread(() -> tvErrorCount.setText(
                    count == 0 ? "No errors yet — keep practicing!"
                               : count + " question(s) to retry"));
        }).start();
    }

    private PracticeConfig buildConfig(String moduleId, String label, String sessionMode,
                                       int totalQuestions) {
        PracticeConfig cfg = new PracticeConfig();
        cfg.moduleId = moduleId;
        cfg.moduleName = label;
        cfg.fromRange = 2;
        cfg.toRange = 99;
        cfg.numbersInQuestion = 2;
        cfg.difficulty = Constants.DIFF_MEDIUM;
        cfg.questionMode = Constants.MODE_NUMBER_RANGE;
        cfg.questionType = Constants.TYPE_MULTIPLE_CHOICE;
        cfg.totalQuestions = totalQuestions;
        return cfg;
    }

    private void launch(PracticeConfig cfg) {
        Intent i = new Intent(requireContext(), PracticeActivity.class);
        i.putExtra(PracticeConfig.EXTRA_KEY, cfg);
        // Pass session mode through an extra; PracticeActivity defaults to PRACTICE.
        if ("Daily Quiz".equals(cfg.moduleName)) {
            i.putExtra("session_mode", Constants.SESSION_QUIZ);
        } else if (Constants.MODULE_WORKOUT.equals(cfg.moduleName)) {
            i.putExtra("session_mode", Constants.SESSION_WORKOUT);
        }
        startActivity(i);
    }

    private void toast(String s) {
        Toast.makeText(requireContext(), s, Toast.LENGTH_SHORT).show();
    }
}
