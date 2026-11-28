package com.creatorhub.ui.shots;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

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
 * Shot list for one project. Supports add, edit, delete, reorder with the
 * up/down buttons and drag and drop ({@link ItemTouchHelper}).
 */
public class ShotListFragment extends Fragment implements ShotAdapter.Listener {

    private static final String ARG_PROJECT_ID = "arg_project_id";

    private ShotViewModel viewModel;
    private ShotAdapter adapter;
    private TextView emptyView;
    private TextView runtimeView;

    public static ShotListFragment newInstance(long projectId) {
        ShotListFragment fragment = new ShotListFragment();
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
        return inflater.inflate(R.layout.fragment_shot_list, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(requireActivity()).get(ShotViewModel.class);
        adapter = new ShotAdapter(this);
        emptyView = view.findViewById(R.id.emptyShots);
        runtimeView = view.findViewById(R.id.runtimeTotal);

        RecyclerView list = view.findViewById(R.id.shotList);
        list.setLayoutManager(new LinearLayoutManager(requireContext()));
        list.setAdapter(adapter);

        // Drag to reorder (fallback: the up/down buttons).
        ItemTouchHelper.Callback callback = new ItemTouchHelper.SimpleCallback(
                ItemTouchHelper.UP | ItemTouchHelper.DOWN, 0) {
            @Override
            public boolean onMove(@NonNull RecyclerView recyclerView,
                                  @NonNull RecyclerView.ViewHolder viewHolder,
                                  @NonNull RecyclerView.ViewHolder target) {
                viewModel.reorder(viewHolder.getBindingAdapterPosition(),
                        target.getBindingAdapterPosition());
                return true;
            }

            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
            }
        };
        new ItemTouchHelper(callback).attachToRecyclerView(list);

        view.findViewById(R.id.fabAddShot).setOnClickListener(v -> {
            Intent intent = new Intent(requireContext(), ShotEditActivity.class);
            intent.putExtra(ShotEditActivity.EXTRA_PROJECT_ID, projectId());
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
        });
    }

    private long projectId() {
        return getArguments() != null ? getArguments().getLong(ARG_PROJECT_ID) : -1;
    }

    @Override
    public void onShotClicked(Shot shot) {
        Intent intent = new Intent(requireContext(), ShotEditActivity.class);
        intent.putExtra(ShotEditActivity.EXTRA_PROJECT_ID, projectId());
        intent.putExtra(ShotEditActivity.EXTRA_SHOT_ID, shot.id);
        startActivity(intent);
    }

    @Override
    public void onMoveUp(Shot shot) {
        viewModel.moveUp(shot);
    }

    @Override
    public void onMoveDown(Shot shot) {
        viewModel.moveDown(shot);
    }

    @Override
    public void onDelete(Shot shot) {
        viewModel.delete(shot);
    }
}
