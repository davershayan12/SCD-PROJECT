package com.creatorhub.ui.storyboard;

import android.graphics.BitmapFactory;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.creatorhub.R;
import com.creatorhub.data.model.Shot;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

/** Adapter pattern: renders storyboard frames with image, number, caption, duration. */
public class StoryboardAdapter extends RecyclerView.Adapter<StoryboardAdapter.FrameViewHolder> {

    public interface Listener {
        void onDeleteFrame(Shot shot, int position);
    }

    private final List<Shot> frames = new ArrayList<>();
    private final Listener listener;

    public StoryboardAdapter(Listener listener) {
        this.listener = listener;
    }

    public void submit(List<Shot> shots) {
        frames.clear();
        if (shots != null) {
            frames.addAll(shots);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public FrameViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_storyboard_frame, parent, false);
        return new FrameViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull FrameViewHolder holder, int position) {
        final Shot shot = frames.get(position);
        holder.number.setText(String.valueOf(position + 1));
        holder.caption.setText(shot.caption == null || shot.caption.isEmpty()
                ? shot.description : shot.caption);
        holder.duration.setText(shot.durationSec + "s");
        holder.description.setText(shot.description);

        if (shot.imagePath != null && new File(shot.imagePath).exists()) {
            holder.image.setVisibility(View.VISIBLE);
            holder.number.setVisibility(View.GONE);
            holder.image.setImageBitmap(BitmapFactory.decodeFile(shot.imagePath));
        } else {
            holder.image.setVisibility(View.GONE);
            holder.number.setVisibility(View.VISIBLE);
        }

        holder.delete.setOnClickListener(v -> listener.onDeleteFrame(shot, position));
    }

    @Override
    public int getItemCount() {
        return frames.size();
    }

    static class FrameViewHolder extends RecyclerView.ViewHolder {
        final ImageView image;
        final TextView number;
        final TextView caption;
        final TextView duration;
        final TextView description;
        final ImageButton delete;

        FrameViewHolder(@NonNull View itemView) {
            super(itemView);
            image = itemView.findViewById(R.id.frameImage);
            number = itemView.findViewById(R.id.frameNumberBadge);
            caption = itemView.findViewById(R.id.frameCaption);
            duration = itemView.findViewById(R.id.frameDuration);
            description = itemView.findViewById(R.id.frameDescription);
            delete = itemView.findViewById(R.id.buttonDeleteFrame);
        }
    }
}
