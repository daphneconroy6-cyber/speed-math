package com.speedcalc.ai.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.button.MaterialButton;
import com.speedcalc.ai.R;
import com.speedcalc.ai.activities.AiReportActivity;
import com.speedcalc.ai.activities.AttemptHistoryActivity;
import com.speedcalc.ai.activities.LoginActivity;
import com.speedcalc.ai.activities.SettingsActivity;
import com.speedcalc.ai.models.User;
import com.speedcalc.ai.utils.ScoreCalculator;
import com.speedcalc.ai.utils.SessionManager;

public class AccountFragment extends Fragment {

    private TextView tvName, tvEmail, tvLevel, tvPoints, tvStreak;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_account, container, false);

        tvName = v.findViewById(R.id.tvAccName);
        tvEmail = v.findViewById(R.id.tvAccEmail);
        tvLevel = v.findViewById(R.id.tvAccLevel);
        tvPoints = v.findViewById(R.id.tvAccPoints);
        tvStreak = v.findViewById(R.id.tvAccStreak);

        v.findViewById(R.id.rowAiReport).setOnClickListener(x ->
                startActivity(new Intent(requireContext(), AiReportActivity.class)));
        v.findViewById(R.id.rowHistory).setOnClickListener(x ->
                startActivity(new Intent(requireContext(), AttemptHistoryActivity.class)));
        v.findViewById(R.id.rowSettings).setOnClickListener(x ->
                startActivity(new Intent(requireContext(), SettingsActivity.class)));

        MaterialButton btnSignOut = v.findViewById(R.id.btnSignOut);
        btnSignOut.setOnClickListener(x -> {
            new SessionManager(requireContext()).logout();
            Intent i = new Intent(requireContext(), LoginActivity.class);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(i);
        });

        return v;
    }

    @Override
    public void onResume() {
        super.onResume();
        User u = new SessionManager(requireContext()).currentUser();
        if (u == null) return;
        tvName.setText(u.getName());
        tvEmail.setText(u.getEmail());
        tvPoints.setText(String.valueOf(u.getPoints()));
        tvLevel.setText(ScoreCalculator.levelForPoints(u.getPoints()));
        tvStreak.setText(String.valueOf(u.getCurrentStreak()));
    }
}
