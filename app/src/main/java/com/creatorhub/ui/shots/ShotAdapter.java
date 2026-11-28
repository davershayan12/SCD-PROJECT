package com.creatorhub.ui.shots;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.creatorhub.R;
import com.creatorhub.data.model.Shot;

import java.util.ArrayList;
import java.util.List;

/** Adapter pattern: renders the shot list rows. */
public class ShotAdapter extends RecyclerView.Adapter<ShotAdapter.ShotViewHolder> {

    public interface Listener {
        void onShotClicked(Shot shot);

        void onMoveUp(Shot shot);

        void onMoveDown(Shot shot);

        void onDelete(Shot shot);
    }

    private final List<Shot> items = new ArrayList<>();
    private final Listener listener;

    public ShotAdapter(Listener listener) {
        this.listener = listener;
    }

    public void submit(List<Shot> shots) {
        items.clear();
        if (shots != null) {
            items.addAll(shots);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ShotViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_shot, parent, false);
        return new ShotViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ShotViewHolder holder, int position) {
        final Shot shot = items.get(position);
        holder.number.setText(String.valueOf(position + 1));
        holder.description.setText(shot.description);
        String meta = (shot.cameraAngle == null ? "" : shot.cameraAngle)
                + (shot.location == null || shot.location.isEmpty() ? "" : " · " + shot.location)
                + " · " + shot.durationSec + "s"
                + (shot.done ? "  ✓" : "");
        holder.meta.setText(meta);

        holder.itemView.setOnClickListener(v -> listener.onShotClicked(shot));
        holder.up.setOnClickListener(v -> listener.onMoveUp(shot));
        holder.down.setOnClickListener(v -> listener.onMoveDown(shot));
        holder.delete.setOnClickListener(v -> listener.onDelete(shot));

        holder.up.setVisibility(position == 0 ? View.INVISIBLE : View.VISIBLE);
        holder.down.setVisibility(
                position == items.size() - 1 ? View.INVISIBLE : View.VISIBLE);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ShotViewHolder extends RecyclerView.ViewHolder {
        final TextView number;
        final TextView description;
        final TextView meta;
        final ImageButton up;
        final ImageButton down;
        final ImageButton delete;

        ShotViewHolder(@NonNull View itemView) {
            super(itemView);
            number = itemView.findViewById(R.id.shotNumber);
            description = itemView.findViewById(R.id.shotDescription);
            meta = itemView.findViewById(R.id.shotMeta);
            up = itemView.findViewById(R.id.buttonShotUp);
            down = itemView.findViewById(R.id.buttonShotDown);
            delete = itemView.findViewById(R.id.buttonShotDelete);
        }
    }
}
