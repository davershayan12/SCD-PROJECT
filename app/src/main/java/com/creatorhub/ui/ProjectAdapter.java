package com.creatorhub.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.creatorhub.R;
import com.creatorhub.data.model.Project;
import com.creatorhub.pattern.command.StatusTransitions;
import com.creatorhub.util.DateUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * Adapter pattern: connects the project data to the RecyclerView.
 */
public class ProjectAdapter extends RecyclerView.Adapter<ProjectAdapter.ProjectViewHolder> {

    public interface Listener {
        void onProjectClicked(Project project);

        void onMoveNext(Project project);

        void onMoveBack(Project project);

        void onProjectLongClicked(Project project);
    }

    private final List<Project> items = new ArrayList<>();
    private final Listener listener;

    public ProjectAdapter(Listener listener) {
        this.listener = listener;
    }

    public void submit(List<Project> projects) {
        items.clear();
        if (projects != null) {
            items.addAll(projects);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ProjectViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_project, parent, false);
        return new ProjectViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProjectViewHolder holder, int position) {
        final Project project = items.get(position);
        holder.title.setText(project.title);
        holder.platform.setText(project.platform == null ? "" : project.platform);
        holder.status.setText(project.status == null ? "" : project.status.name());
        holder.deadline.setText(DateUtils.formatDate(project.deadline));

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onProjectClicked(project);
            }
        });
        holder.itemView.setOnLongClickListener(v -> {
            if (listener != null) {
                listener.onProjectLongClicked(project);
                return true;
            }
            return false;
        });

        holder.next.setVisibility(
                StatusTransitions.canMoveForward(project.status) ? View.VISIBLE : View.GONE);
        holder.back.setVisibility(
                StatusTransitions.canMoveBackward(project.status) ? View.VISIBLE : View.GONE);

        holder.next.setOnClickListener(v -> {
            if (listener != null) {
                listener.onMoveNext(project);
            }
        });
        holder.back.setOnClickListener(v -> {
            if (listener != null) {
                listener.onMoveBack(project);
            }
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ProjectViewHolder extends RecyclerView.ViewHolder {
        final TextView title;
        final TextView platform;
        final TextView status;
        final TextView deadline;
        final TextView next;
        final TextView back;

        ProjectViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.projectTitle);
            platform = itemView.findViewById(R.id.projectPlatform);
            status = itemView.findViewById(R.id.projectStatus);
            deadline = itemView.findViewById(R.id.projectDeadline);
            next = itemView.findViewById(R.id.buttonMoveNext);
            back = itemView.findViewById(R.id.buttonMoveBack);
        }
    }
}
