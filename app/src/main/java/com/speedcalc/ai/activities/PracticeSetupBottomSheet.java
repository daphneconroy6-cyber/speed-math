package com.speedcalc.ai.activities;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.android.material.button.MaterialButton;
import com.speedcalc.ai.R;
import com.speedcalc.ai.models.ModuleItem;
import com.speedcalc.ai.models.PracticeConfig;
import com.speedcalc.ai.utils.Constants;

/**
 * Configures the upcoming practice session (range, count, difficulty, answer mode)
 * and returns a {@link PracticeConfig} via {@link SetupListener}.
 */
public class PracticeSetupBottomSheet extends BottomSheetDialogFragment {

    public interface SetupListener {
        void onStart(PracticeConfig config);
    }

    private static final String ARG_MODULE = "module";

    private ModuleItem module;
    private SetupListener listener;

    // UI state
    private String answerType = Constants.TYPE_DIRECT_INPUT;
    private int selectedNumbers = 2;
    private String selectedDifficulty = Constants.DIFF_MEDIUM;
    private int selectedTotal = 10;

    private TextView chipDirect, chipMcq;
    private LinearLayout groupNumbers, groupDifficulty, groupTotal;
    private EditText etFrom, etTo;

    public static PracticeSetupBottomSheet newInstance(ModuleItem item) {
        PracticeSetupBottomSheet f = new PracticeSetupBottomSheet();
        Bundle b = new Bundle();
        b.putSerializable(ARG_MODULE, item);
        f.setArguments(b);
        return f;
    }

    public void setListener(SetupListener listener) { this.listener = listener; }

    @Override
    public int getTheme() { return R.style.Theme_SpeedCalcAI_BottomSheet; }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.bottom_sheet_practice_setup, container, false);
        module = (ModuleItem) requireArguments().getSerializable(ARG_MODULE);

        TextView tvModule = v.findViewById(R.id.tvSetupModule);
        if (module != null) {
            tvModule.setText(module.getModuleName());
            answerType = module.getQuestionType();
            selectedDifficulty = module.getDefaultDifficulty();
        }

        chipDirect = v.findViewById(R.id.chipAnsDirect);
        chipMcq = v.findViewById(R.id.chipAnsMcq);
        groupNumbers = v.findViewById(R.id.groupNumbers);
        groupDifficulty = v.findViewById(R.id.groupDifficulty);
        groupTotal = v.findViewById(R.id.groupTotal);
        etFrom = v.findViewById(R.id.etFrom);
        etTo = v.findViewById(R.id.etTo);

        chipDirect.setOnClickListener(x -> {
            answerType = Constants.TYPE_DIRECT_INPUT;
            updateAnswerChips();
        });
        chipMcq.setOnClickListener(x -> {
            answerType = Constants.TYPE_MULTIPLE_CHOICE;
            updateAnswerChips();
        });
        updateAnswerChips();

        buildChipGroup(groupNumbers, new int[]{2, 3, 4, 5}, selectedNumbers, n -> selectedNumbers = n);
        buildChipGroup(groupTotal, new int[]{10, 15, 20, 30}, selectedTotal, n -> selectedTotal = n);

        buildStringChipGroup(groupDifficulty,
                new String[]{Constants.DIFF_EASY, Constants.DIFF_MEDIUM, Constants.DIFF_HARD},
                selectedDifficulty, s -> selectedDifficulty = s);

        MaterialButton btnCancel = v.findViewById(R.id.btnSetupCancel);
        MaterialButton btnStart = v.findViewById(R.id.btnSetupStart);
        btnCancel.setOnClickListener(x -> dismiss());
        btnStart.setOnClickListener(x -> onStartClicked());

        return v;
    }

    private void updateAnswerChips() {
        boolean direct = Constants.TYPE_DIRECT_INPUT.equals(answerType);
        selectChip(chipDirect, direct);
        selectChip(chipMcq, !direct);
    }

    private void selectChip(TextView chip, boolean selected) {
        chip.setBackgroundResource(selected ? R.drawable.bg_chip_selected
                : R.drawable.bg_chip_unselected);
        chip.setTextColor(getResources().getColor(
                selected ? R.color.white : R.color.text_gray, null));
    }

    private interface IntPick { void pick(int value); }
    private interface StringPick { void pick(String value); }

    private void buildChipGroup(LinearLayout group, int[] options,
                                int initial, IntPick pick) {
        Context ctx = requireContext();
        group.removeAllViews();
        TextView[] views = new TextView[options.length];
        for (int i = 0; i < options.length; i++) {
            final int value = options[i];
            TextView t = buildChip(ctx, String.valueOf(value), value == initial);
            t.setOnClickListener(x -> {
                pick.pick(value);
                for (int j = 0; j < options.length; j++) {
                    selectChip(views[j], options[j] == value);
                }
            });
            views[i] = t;
            group.addView(t);
        }
    }

    private void buildStringChipGroup(LinearLayout group, String[] options,
                                      String initial, StringPick pick) {
        Context ctx = requireContext();
        group.removeAllViews();
        TextView[] views = new TextView[options.length];
        for (int i = 0; i < options.length; i++) {
            final String value = options[i];
            TextView t = buildChip(ctx, value, value.equals(initial));
            t.setOnClickListener(x -> {
                pick.pick(value);
                for (int j = 0; j < options.length; j++) {
                    selectChip(views[j], options[j].equals(value));
                }
            });
            views[i] = t;
            group.addView(t);
        }
    }

    private TextView buildChip(Context ctx, String label, boolean selected) {
        TextView t = new TextView(ctx);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        int m = dp(4);
        lp.setMargins(m, m, m, m);
        t.setLayoutParams(lp);
        t.setGravity(android.view.Gravity.CENTER);
        int p = dp(10);
        t.setPadding(p, p, p, p);
        t.setText(label);
        selectChip(t, selected);
        return t;
    }

    private int dp(int dp) {
        return (int) (dp * getResources().getDisplayMetrics().density);
    }

    private void onStartClicked() {
        int from, to;
        try {
            from = Integer.parseInt(etFrom.getText().toString().trim());
            to = Integer.parseInt(etTo.getText().toString().trim());
        } catch (NumberFormatException e) {
            toast("Enter a valid number range"); return;
        }
        if (from < 0 || to <= from) {
            toast("\"To\" must be greater than \"From\""); return;
        }

        PracticeConfig cfg = new PracticeConfig();
        cfg.moduleId = module != null ? module.getModuleId() : Constants.MODULE_ADDITION;
        cfg.moduleName = module != null ? module.getModuleName() : "Addition";
        cfg.fromRange = from;
        cfg.toRange = to;
        cfg.numbersInQuestion = selectedNumbers;
        cfg.difficulty = selectedDifficulty;
        cfg.questionMode = Constants.MODE_NUMBER_RANGE;
        cfg.questionType = answerType;
        cfg.totalQuestions = selectedTotal;

        if (listener != null) listener.onStart(cfg);
        dismiss();
    }

    private void toast(String s) {
        Toast.makeText(requireContext(), s, Toast.LENGTH_SHORT).show();
    }
}
