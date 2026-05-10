package com.speedcalc.ai.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.speedcalc.ai.R;
import com.speedcalc.ai.database.Attempt;
import com.speedcalc.ai.utils.DateUtils;

import java.util.List;
import java.util.Locale;

public class AttemptHistoryAdapter extends RecyclerView.Adapter<AttemptHistoryAdapter.VH> {

    public interface OnAttemptClick {
        void onReview(Attempt attempt);
    }

    private final List<Attempt> items;
    private final OnAttemptClick listener;

    public AttemptHistoryAdapter(List<Attempt> items, OnAttemptClick listener) {
        this.items = items;
        this.listener = listener;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_attempt_history, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Attempt a = items.get(position);
        h.tvModule.setText(a.moduleName);
        h.tvAccuracy.setText(String.format(Locale.getDefault(), "%.0f%%", a.accuracy));
        h.tvDate.setText(DateUtils.formatDateTime(a.createdAt));
        h.tvCorrect.setText("\u2713 " + a.correctCount);
        h.tvWrong.setText("\u2717 " + a.wrongCount);
        h.tvSkipped.setText("\u27F8 " + a.skippedCount);
        h.tvDuration.setText(DateUtils.formatDuration(a.durationMillis));

        View.OnClickListener click = v -> {
            if (listener != null) listener.onReview(a);
        };
        h.btnReview.setOnClickListener(click);
        h.itemView.setOnClickListener(click);
    }

    @Override
    public int getItemCount() { return items.size(); }

    static class VH extends RecyclerView.ViewHolder {
        final TextView tvModule, tvAccuracy, tvDate, tvCorrect, tvWrong, tvSkipped,
                tvDuration, btnReview;

        VH(@NonNull View itemView) {
            super(itemView);
            tvModule = itemView.findViewById(R.id.tvHistModule);
            tvAccuracy = itemView.findViewById(R.id.tvHistAccuracy);
            tvDate = itemView.findViewById(R.id.tvHistDate);
            tvCorrect = itemView.findViewById(R.id.tvHistCorrect);
            tvWrong = itemView.findViewById(R.id.tvHistWrong);
            tvSkipped = itemView.findViewById(R.id.tvHistSkipped);
            tvDuration = itemView.findViewById(R.id.tvHistDuration);
            btnReview = itemView.findViewById(R.id.btnHistReview);
        }
    }
}
