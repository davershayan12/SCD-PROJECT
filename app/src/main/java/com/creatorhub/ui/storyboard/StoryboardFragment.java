package com.creatorhub.ui.storyboard;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.creatorhub.R;
import com.creatorhub.data.model.Shot;
import com.creatorhub.util.DateUtils;
import com.creatorhub.viewmodel.ShotViewModel;

/**
 * Storyboard tab (Phase 7): frames with drag-to-reorder, undo/redo through
 * the Command pattern, total runtime estimate and full-screen present mode.
 */
public class StoryboardFragment extends Fragment implements StoryboardAdapter.Listener {

    private static final String ARG_PROJECT_ID = "arg_project_id";

    private ShotViewModel viewModel;
    private StoryboardAdapter adapter;
    private TextView emptyView;
    private TextView runtimeView;
    private androidx.appcompat.widget.ImageButton undoButton;
    private androidx.appcompat.widget.ImageButton redoButton;

    public static StoryboardFragment newInstance(long projectId) {
        StoryboardFragment fragment = new StoryboardFragment();
        Bundle args = new Bundle();
        args.putLong(ARG_PROJECT_ID, projectId);
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_storyboard, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(requireActivity()).get(ShotViewModel.class);
        adapter = new StoryboardAdapter(this);
        emptyView = view.findViewById(R.id.emptyStoryboard);
        runtimeView = view.findViewById(R.id.storyboardRuntime);
        undoButton = view.findViewById(R.id.buttonUndo);
        redoButton = view.findViewById(R.id.buttonRedo);

        RecyclerView list = view.findViewById(R.id.storyboardList);
        list.setLayoutManager(new LinearLayoutManager(requireContext()));
        list.setAdapter(adapter);

        // Drag frames to reorder; the move is a ReorderCommand (undoable).
        new ItemTouchHelper(new ItemTouchHelper.SimpleCallback(
                ItemTouchHelper.UP | ItemTouchHelper.DOWN, 0) {
            @Override
            public boolean onMove(@NonNull RecyclerView recyclerView,
                                  @NonNull RecyclerView.ViewHolder viewHolder,
                                  @NonNull RecyclerView.ViewHolder target) {
                int from = viewHolder.getBindingAdapterPosition();
                int to = target.getBindingAdapterPosition();
                if (from < 0 || to < 0) {
                    return false;
                }
                viewModel.reorderWithUndo(from, to);
                return true;
            }

            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
            }
        }).attachToRecyclerView(list);

        undoButton.setOnClickListener(v -> {
            if (!viewModel.undo()) {
                Toast.makeText(requireContext(), "Nothing to undo", Toast.LENGTH_SHORT).show();
            }
        });
        redoButton.setOnClickListener(v -> {
            if (!viewModel.redo()) {
                Toast.makeText(requireContext(), "Nothing to redo", Toast.LENGTH_SHORT).show();
            }
        });

        view.findViewById(R.id.buttonPresent).setOnClickListener(v -> {
            Intent intent = new Intent(requireContext(), PresentActivity.class);
            intent.putExtra(PresentActivity.EXTRA_PROJECT_ID,
                    getArguments() != null ? getArguments().getLong(ARG_PROJECT_ID) : -1);
            startActivity(intent);
        });

        if (getArguments() != null) {
            viewModel.loadForProject(getArguments().getLong(ARG_PROJECT_ID));
        }

        viewModel.shots().observe(getViewLifecycleOwner(), shots -> {
            adapter.submit(shots);
            emptyView.setVisibility(
                    shots == null || shots.isEmpty() ? View.VISIBLE : View.GONE);
            runtimeView.setText(getString(R.string.total_runtime) + ": "
                    + DateUtils.shortRuntime(viewModel.totalRuntimeSec(shots)));
            updateHistoryButtons();
        });
    }

    private void updateHistoryButtons() {
        undoButton.setEnabled(viewModel.history().canUndo());
        redoButton.setEnabled(viewModel.history().canRedo());
        undoButton.setAlpha(viewModel.history().canUndo() ? 1f : 0.4f);
        redoButton.setAlpha(viewModel.history().canRedo() ? 1f : 0.4f);
    }

    @Override
    public void onDeleteFrame(Shot shot, int position) {
        viewModel.deleteWithUndo(shot, position);
        Toast.makeText(requireContext(), "Frame deleted - undo available", Toast.LENGTH_SHORT).show();
    }
}
