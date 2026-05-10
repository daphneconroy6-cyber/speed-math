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
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.speedcalc.ai.R;
import com.speedcalc.ai.activities.AttemptHistoryActivity;
import com.speedcalc.ai.activities.PracticeSetupBottomSheet;
import com.speedcalc.ai.adapters.ModuleAdapter;
import com.speedcalc.ai.models.ModuleItem;
import com.speedcalc.ai.models.PracticeConfig;
import com.speedcalc.ai.utils.Constants;

import java.util.ArrayList;
import java.util.List;

/**
 * Home tab. Shows module tiles grouped by category and opens a
 * {@link PracticeSetupBottomSheet} when a module is tapped.
 */
public class PracticeFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_practice, container, false);

        setupGrid(v.findViewById(R.id.rvBasics), basicsModules());
        setupGrid(v.findViewById(R.id.rvQuickRecall), quickRecallModules());
        setupGrid(v.findViewById(R.id.rvMisc), miscModules());

        TextView btnHistory = v.findViewById(R.id.btnOpenHistory);
        btnHistory.setOnClickListener(x ->
                startActivity(new Intent(requireContext(), AttemptHistoryActivity.class)));

        return v;
    }

    private void setupGrid(RecyclerView rv, List<ModuleItem> items) {
        rv.setLayoutManager(new GridLayoutManager(requireContext(), 3));
        rv.setAdapter(new ModuleAdapter(items, this::openSetup));
    }

    private void openSetup(ModuleItem m) {
        PracticeSetupBottomSheet sheet = PracticeSetupBottomSheet.newInstance(m);
        sheet.setListener(cfg -> launchPractice(cfg));
        sheet.show(getParentFragmentManager(), "setup");
    }

    private void launchPractice(PracticeConfig cfg) {
        Intent intent = new Intent(requireContext(),
                com.speedcalc.ai.activities.PracticeActivity.class);
        intent.putExtra(PracticeConfig.EXTRA_KEY, cfg);
        startActivity(intent);
    }

    // --- module catalogs ---

    private List<ModuleItem> basicsModules() {
        List<ModuleItem> list = new ArrayList<>();
        list.add(m(Constants.MODULE_ADDITION, "Addition", "Basics"));
        list.add(m(Constants.MODULE_SUBTRACTION, "Subtraction", "Basics"));
        list.add(m(Constants.MODULE_MULTIPLICATION, "Multiplication", "Basics"));
        list.add(m(Constants.MODULE_DIVISION, "Division", "Basics"));
        list.add(m(Constants.MODULE_COMPLEXITY, "Complexity", "Basics"));
        list.add(m(Constants.MODULE_WORKOUT, "Basics Workout", "Basics"));
        return list;
    }

    private List<ModuleItem> quickRecallModules() {
        // For now these point to the Multiplication generator as a placeholder;
        // dedicated generators can be plugged in later.
        List<ModuleItem> list = new ArrayList<>();
        list.add(m(Constants.MODULE_MULTIPLICATION, "Square", "Quick Recall"));
        list.add(m(Constants.MODULE_MULTIPLICATION, "Cube", "Quick Recall"));
        list.add(m(Constants.MODULE_MULTIPLICATION, "Table", "Quick Recall"));
        list.add(m(Constants.MODULE_WORKOUT, "Quick Workout", "Quick Recall"));
        return list;
    }

    private List<ModuleItem> miscModules() {
        List<ModuleItem> list = new ArrayList<>();
        list.add(m(Constants.MODULE_SIMPLIFICATION, "Simplification", "Miscellaneous"));
        list.add(m(Constants.MODULE_QUADRATIC, "Quadratic", "Miscellaneous"));
        list.add(m(Constants.MODULE_WORKOUT, "Mixed Workout", "Miscellaneous"));
        return list;
    }

    private static ModuleItem m(String id, String name, String category) {
        return new ModuleItem(id, name, category,
                R.drawable.ic_practice,
                Constants.TYPE_DIRECT_INPUT,
                Constants.DIFF_MEDIUM);
    }
}
