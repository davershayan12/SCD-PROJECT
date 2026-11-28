package com.creatorhub.ui.checklist;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.creatorhub.R;
import com.creatorhub.data.model.ChecklistItem;

import java.util.ArrayList;
import java.util.List;

/** Adapter pattern: renders checklist rows with their tick box. */
public class ChecklistAdapter extends RecyclerView.Adapter<ChecklistAdapter.ChecklistViewHolder> {

    public interface Listener {
        void onToggle(ChecklistItem item);

        void onDelete(ChecklistItem item);
    }

    private final List<ChecklistItem> items = new ArrayList<>();
    private final Listener listener;

    public ChecklistAdapter(Listener listener) {
        this.listener = listener;
    }

    public void submit(List<ChecklistItem> list) {
        items.clear();
        if (list != null) {
            items.addAll(list);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ChecklistViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_checklist, parent, false);
        return new ChecklistViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ChecklistViewHolder holder, int position) {
        final ChecklistItem item = items.get(position);
        // Clear the listener first so recycling does not fire stale toggles.
        holder.done.setOnCheckedChangeListener(null);
        holder.done.setChecked(item.done);
        holder.label.setText(item.label);
        holder.category.setText(item.category == null ? "" : item.category.name());
        holder.done.setOnCheckedChangeListener((CompoundButton button, boolean checked) -> {
            if (checked != item.done) {
                listener.onToggle(item);
            }
        });
        holder.delete.setOnClickListener(v -> listener.onDelete(item));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ChecklistViewHolder extends RecyclerView.ViewHolder {
        final CheckBox done;
        final TextView label;
        final TextView category;
        final ImageButton delete;

        ChecklistViewHolder(@NonNull View itemView) {
            super(itemView);
            done = itemView.findViewById(R.id.checklistDone);
            label = itemView.findViewById(R.id.checklistLabel);
            category = itemView.findViewById(R.id.checklistCategory);
            delete = itemView.findViewById(R.id.buttonChecklistDelete);
        }
    }
}
