package com.creatorhub.ui.checklist;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.creatorhub.R;
import com.creatorhub.data.model.ChecklistCategory;
import com.creatorhub.data.model.ChecklistItem;
import com.creatorhub.viewmodel.ChecklistViewModel;
import com.google.android.material.textfield.TextInputEditText;

/** Production checklist tab (Phase 4). */
public class ChecklistFragment extends Fragment implements ChecklistAdapter.Listener {

    private static final String ARG_PROJECT_ID = "arg_project_id";

    private ChecklistViewModel viewModel;
    private ChecklistAdapter adapter;
    private TextView emptyView;
    private TextView progressView;

    public static ChecklistFragment newInstance(long projectId) {
        ChecklistFragment fragment = new ChecklistFragment();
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
        return inflater.inflate(R.layout.fragment_checklist, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(requireActivity()).get(ChecklistViewModel.class);
        adapter = new ChecklistAdapter(this);
        emptyView = view.findViewById(R.id.emptyChecklist);
        progressView = view.findViewById(R.id.checklistProgress);

        RecyclerView list = view.findViewById(R.id.checklistList);
        list.setLayoutManager(new LinearLayoutManager(requireContext()));
        list.setAdapter(adapter);

        view.findViewById(R.id.fabAddChecklistItem).setOnClickListener(v -> showAddDialog());

        if (getArguments() != null) {
            viewModel.loadForProject(getArguments().getLong(ARG_PROJECT_ID));
        }

        viewModel.items().observe(getViewLifecycleOwner(), items -> {
            adapter.submit(items);
            emptyView.setVisibility(
                    items == null || items.isEmpty() ? View.VISIBLE : View.GONE);
        });
        viewModel.progress().observe(getViewLifecycleOwner(), p -> {
            if (p != null) {
                progressView.setText(getString(R.string.checklist_progress, p[0], p[1]));
            }
        });
    }

    private void showAddDialog() {
        long projectId = getArguments() != null ? getArguments().getLong(ARG_PROJECT_ID) : -1;
        View dialogView = LayoutInflater.from(requireContext())
                .inflate(R.layout.dialog_add_checklist, null, false);
        TextInputEditText labelInput = dialogView.findViewById(R.id.inputChecklistLabel);
        android.widget.Spinner categorySpinner = dialogView.findViewById(R.id.spinnerCategory);
        categorySpinner.setAdapter(new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_dropdown_item, ChecklistCategory.values()));

        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.tab_checklist)
                .setView(dialogView)
                .setPositiveButton(android.R.string.ok, (d, w) -> {
                    String label = labelInput.getText() == null ? "" : labelInput.getText().toString();
                    if (!label.trim().isEmpty()) {
                        viewModel.add((ChecklistCategory) categorySpinner.getSelectedItem(),
                                label.trim(), projectId);
                    } else {
                        Toast.makeText(requireContext(), "Label is required", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    @Override
    public void onToggle(ChecklistItem item) {
        viewModel.toggle(item);
    }

    @Override
    public void onDelete(ChecklistItem item) {
        viewModel.delete(item);
    }
}
