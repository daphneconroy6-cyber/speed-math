package com.speedcalc.ai.fragments;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.components.Description;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.speedcalc.ai.R;
import com.speedcalc.ai.activities.AiReportActivity;
import com.speedcalc.ai.database.AppDatabase;
import com.speedcalc.ai.database.Attempt;
import com.speedcalc.ai.database.AttemptQuestion;
import com.speedcalc.ai.models.UserStats;
import com.speedcalc.ai.utils.StatsCalculator;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class DashboardFragment extends Fragment {

    private TextView tvAttempts, tvAccuracy, tvAvgTime, tvCorrect, tvWrong, tvSkipped;
    private TextView tvReportBody;
    private LineChart accuracyChart;
    private PieChart modulePie;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_dashboard, container, false);

        tvAttempts = v.findViewById(R.id.tvStatAttempts);
        tvAccuracy = v.findViewById(R.id.tvStatAccuracy);
        tvAvgTime = v.findViewById(R.id.tvStatAvgTime);
        tvCorrect = v.findViewById(R.id.tvStatCorrect);
        tvWrong = v.findViewById(R.id.tvStatWrong);
        tvSkipped = v.findViewById(R.id.tvStatSkipped);
        tvReportBody = v.findViewById(R.id.tvReportBody);

        accuracyChart = v.findViewById(R.id.accuracyChart);
        modulePie = v.findViewById(R.id.modulePie);

        styleCharts();

        v.findViewById(R.id.btnOpenAiReport).setOnClickListener(x ->
                startActivity(new Intent(requireContext(), AiReportActivity.class)));

        return v;
    }

    @Override
    public void onResume() {
        super.onResume();
        loadStats();
    }

    private void loadStats() {
        new Thread(() -> {
            AppDatabase db = AppDatabase.get(requireContext());
            List<Attempt> attempts = db.attemptDao().getAll();
            List<AttemptQuestion> allQs = db.attemptQuestionDao().getAll();

            UserStats s = StatsCalculator.fromAttempts(attempts);
            StatsCalculator.enrichWithTopics(s, allQs);

            requireActivity().runOnUiThread(() -> renderStats(s, attempts));
        }).start();
    }

    private void renderStats(UserStats s, List<Attempt> attempts) {
        tvAttempts.setText(String.valueOf(s.totalAttempts));
        tvAccuracy.setText(String.format(Locale.getDefault(), "%.0f%%", s.accuracy));
        tvAvgTime.setText(String.format(Locale.getDefault(), "%.1fs", s.averageTimeSeconds));
        tvCorrect.setText(String.valueOf(s.totalCorrect));
        tvWrong.setText(String.valueOf(s.totalWrong));
        tvSkipped.setText(String.valueOf(s.totalSkipped));

        String focus = s.weakTopic != null ? s.weakTopic : "more practice";
        String strong = s.strongTopic != null ? s.strongTopic : "keep going";
        if (s.totalAttempts == 0) {
            tvReportBody.setText(
                    "Complete your first practice session to see your AI report here.");
        } else {
            tvReportBody.setText(String.format(Locale.getDefault(),
                    "You worked through %d attempts with %.1f%% accuracy and %.1fs average "
                            + "response time. Focus on: %s. Strong area: %s.",
                    s.totalAttempts, s.accuracy, s.averageTimeSeconds, focus, strong));
        }

        renderAccuracyChart(attempts);
        renderModulePie(attempts);
    }

    private void renderAccuracyChart(List<Attempt> attempts) {
        List<Entry> entries = new ArrayList<>();
        // attempts are returned newest-first, iterate reversed for chronological order.
        List<Attempt> chrono = new ArrayList<>(attempts);
        Collections.reverse(chrono);
        int idx = 0;
        for (Attempt a : chrono) {
            entries.add(new Entry(idx++, (float) a.accuracy));
        }

        LineDataSet ds = new LineDataSet(entries, "Accuracy %");
        ds.setColor(Color.parseColor("#00A9D6"));
        ds.setCircleColor(Color.parseColor("#33C4E6"));
        ds.setLineWidth(2f);
        ds.setCircleRadius(3f);
        ds.setDrawValues(false);

        accuracyChart.setData(new LineData(ds));
        accuracyChart.invalidate();
    }

    private void renderModulePie(List<Attempt> attempts) {
        Map<String, Integer> byModule = new HashMap<>();
        for (Attempt a : attempts) {
            String key = a.moduleName == null ? "Other" : a.moduleName;
            byModule.put(key, byModule.getOrDefault(key, 0) + a.totalQuestions);
        }

        List<PieEntry> entries = new ArrayList<>();
        for (Map.Entry<String, Integer> e : byModule.entrySet()) {
            entries.add(new PieEntry(e.getValue(), e.getKey()));
        }
        PieDataSet ds = new PieDataSet(entries, "");
        int[] palette = {
                Color.parseColor("#00A9D6"),
                Color.parseColor("#20C56B"),
                Color.parseColor("#FF9800"),
                Color.parseColor("#FF4B4B"),
                Color.parseColor("#33C4E6"),
                Color.parseColor("#7C8A92")
        };
        List<Integer> colors = new ArrayList<>();
        for (int c : palette) colors.add(c);
        ds.setColors(colors);
        ds.setValueTextColor(Color.WHITE);

        modulePie.setData(new PieData(ds));
        modulePie.getLegend().setTextColor(Color.WHITE);
        modulePie.invalidate();
    }

    private void styleCharts() {
        Description empty = new Description();
        empty.setText("");

        accuracyChart.setDescription(empty);
        accuracyChart.setNoDataText("No sessions yet");
        accuracyChart.setNoDataTextColor(Color.parseColor("#BDBDBD"));
        accuracyChart.getAxisLeft().setTextColor(Color.parseColor("#BDBDBD"));
        accuracyChart.getAxisRight().setEnabled(false);
        accuracyChart.getXAxis().setTextColor(Color.parseColor("#BDBDBD"));
        accuracyChart.getLegend().setTextColor(Color.WHITE);

        modulePie.setDescription(empty);
        modulePie.setNoDataText("No sessions yet");
        modulePie.setNoDataTextColor(Color.parseColor("#BDBDBD"));
        modulePie.setHoleColor(Color.parseColor("#12242E"));
        modulePie.setCenterTextColor(Color.WHITE);
    }
}
