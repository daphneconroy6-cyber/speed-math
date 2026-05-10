package com.speedcalc.ai.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.speedcalc.ai.R;
import com.speedcalc.ai.models.ModuleItem;

import java.util.List;

public class ModuleAdapter extends RecyclerView.Adapter<ModuleAdapter.VH> {

    public interface OnModuleClick {
        void onClick(ModuleItem item);
    }

    private final List<ModuleItem> items;
    private final OnModuleClick listener;

    public ModuleAdapter(List<ModuleItem> items, OnModuleClick listener) {
        this.items = items;
        this.listener = listener;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_module, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        ModuleItem m = items.get(position);
        h.name.setText(m.getModuleName());
        h.icon.setImageResource(m.getIconRes());
        h.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onClick(m);
        });
    }

    @Override
    public int getItemCount() { return items.size(); }

    static class VH extends RecyclerView.ViewHolder {
        final ImageView icon;
        final TextView name;

        VH(@NonNull View v) {
            super(v);
            icon = v.findViewById(R.id.ivModuleIcon);
            name = v.findViewById(R.id.tvModuleName);
        }
    }
}
