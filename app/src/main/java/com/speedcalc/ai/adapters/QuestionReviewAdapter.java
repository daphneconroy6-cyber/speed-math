package com.speedcalc.ai.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.speedcalc.ai.R;
import com.speedcalc.ai.database.AttemptQuestion;
import com.speedcalc.ai.utils.Constants;
import com.speedcalc.ai.utils.DateUtils;

import java.util.List;

public class QuestionReviewAdapter extends RecyclerView.Adapter<QuestionReviewAdapter.VH> {

    private final List<AttemptQuestion> items;

    public QuestionReviewAdapter(List<AttemptQuestion> items) {
        this.items = items;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_question_review, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        AttemptQuestion q = items.get(position);

        h.tvQText.setText(q.questionText);
        h.tvAttempted.setText(
                q.userAnswer == null || q.userAnswer.isEmpty() ? "-" : q.userAnswer);
        h.tvCorrect.setText(q.correctAnswer);
        h.tvTime.setText(DateUtils.formatDuration(q.timeTakenMillis));
        h.tvStatus.setText(q.status);

        int bg;
        int accent;
        switch (q.status) {
            case Constants.STATUS_CORRECT:
                bg = R.drawable.bg_card_correct;
                accent = R.color.success_green;
                break;
            case Constants.STATUS_SKIPPED:
                bg = R.drawable.bg_card_skipped;
                accent = R.color.skipped_gray;
                break;
            case Constants.STATUS_WRONG:
            default:
                bg = R.drawable.bg_card_wrong;
                accent = R.color.error_red;
                break;
        }
        h.card.setBackgroundResource(bg);
        int accentColor = ContextCompat.getColor(h.itemView.getContext(), accent);
        h.tvStatus.setTextColor(accentColor);
        h.tvCorrect.setTextColor(accentColor);
    }

    @Override
    public int getItemCount() { return items.size(); }

    static class VH extends RecyclerView.ViewHolder {
        final LinearLayout card;
        final TextView tvQText, tvAttempted, tvCorrect, tvTime, tvStatus;

        VH(@NonNull View itemView) {
            super(itemView);
            card = (LinearLayout) itemView;
            tvQText = itemView.findViewById(R.id.tvQText);
            tvAttempted = itemView.findViewById(R.id.tvAttempted);
            tvCorrect = itemView.findViewById(R.id.tvCorrect);
            tvTime = itemView.findViewById(R.id.tvReviewTime);
            tvStatus = itemView.findViewById(R.id.tvReviewStatus);
        }
    }
}
