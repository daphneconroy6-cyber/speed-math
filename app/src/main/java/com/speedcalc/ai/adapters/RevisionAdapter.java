package com.speedcalc.ai.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.speedcalc.ai.R;

import java.util.List;

/**
 * Simple adapter for revision tiles: title + explanation + example.
 */
public class RevisionAdapter extends RecyclerView.Adapter<RevisionAdapter.VH> {

    public static class Tile {
        public final String title;
        public final String body;
        public final String example;

        public Tile(String title, String body, String example) {
            this.title = title;
            this.body = body;
            this.example = example;
        }
    }

    private final List<Tile> items;

    public RevisionAdapter(List<Tile> items) { this.items = items; }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_revision, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Tile t = items.get(position);
        h.title.setText(t.title);
        h.body.setText(t.body);
        h.example.setText(t.example);
    }

    @Override
    public int getItemCount() { return items.size(); }

    static class VH extends RecyclerView.ViewHolder {
        final TextView title, body, example;
        VH(@NonNull View v) {
            super(v);
            title = v.findViewById(R.id.tvRevTitle);
            body = v.findViewById(R.id.tvRevBody);
            example = v.findViewById(R.id.tvRevExample);
        }
    }
}
