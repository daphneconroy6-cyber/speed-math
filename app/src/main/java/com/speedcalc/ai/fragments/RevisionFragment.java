package com.speedcalc.ai.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.speedcalc.ai.R;
import com.speedcalc.ai.adapters.RevisionAdapter;

import java.util.ArrayList;
import java.util.List;

public class RevisionFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_revision, container, false);

        RecyclerView rv = v.findViewById(R.id.rvRevision);
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        rv.setAdapter(new RevisionAdapter(buildTiles()));

        return v;
    }

    private List<RevisionAdapter.Tile> buildTiles() {
        List<RevisionAdapter.Tile> list = new ArrayList<>();

        list.add(new RevisionAdapter.Tile(
                "Addition: Make 10 / 100",
                "Look for pairs that sum to 10 or 100 before adding the leftovers. "
                        + "This cuts down on carry-over work.",
                "Example:\n28 + 72 + 16\n= 100 + 16\n= 116"));

        list.add(new RevisionAdapter.Tile(
                "Subtraction: Round up and correct",
                "Round the subtrahend up to the nearest 10/100 to make the subtraction easy, "
                        + "then add back the extra.",
                "Example:\n84 - 37\n= 84 - 40 + 3\n= 44 + 3\n= 47"));

        list.add(new RevisionAdapter.Tile(
                "Multiplication: Break into tens",
                "Split one number into (tens + units) and distribute.",
                "Example:\n23 × 12\n= 23 × 10 + 23 × 2\n= 230 + 46\n= 276"));

        list.add(new RevisionAdapter.Tile(
                "Division: Simplify with common factors",
                "Reduce the divisor and dividend by any shared factor first.",
                "Example:\n144 ÷ 18\n= 72 ÷ 9\n= 8"));

        list.add(new RevisionAdapter.Tile(
                "Squares: (a+b)² identity",
                "Use (a+b)² = a² + 2ab + b² for numbers near a round base.",
                "Example:\n52² = (50+2)²\n= 2500 + 200 + 4\n= 2704"));

        list.add(new RevisionAdapter.Tile(
                "Percentages",
                "10% is one-tenth, 1% is one-hundredth. Scale up/down from there.",
                "Example:\n15% of 240\n= 10% + 5% = 24 + 12\n= 36"));

        list.add(new RevisionAdapter.Tile(
                "Simplification",
                "Resolve each percentage to its integer value first, then add / subtract.",
                "Example:\n50% of 112 + ? = 40% of 135\n56 + ? = 54\n? = -2"));

        list.add(new RevisionAdapter.Tile(
                "Quadratic roots",
                "For x² + bx + c = 0, factor c into two numbers that sum to −b.",
                "Example:\nx² - 5x + 6 = 0\nFactors of 6 that sum to 5: 2, 3\nRoots: 2 and 3"));

        list.add(new RevisionAdapter.Tile(
                "BODMAS",
                "Order of operations: Brackets, Orders, Division/Multiplication, Addition/Subtraction.",
                "Example:\n12 + 8 × 3 - 4\n= 12 + 24 - 4\n= 32"));

        return list;
    }
}
