package com.creatorhub.ui.script;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.creatorhub.R;
import com.creatorhub.viewmodel.ProjectViewModel;

/**
 * Script notes tab: a plain editor that auto-saves about one second after the
 * user stops typing (Phase 4).
 */
public class ScriptFragment extends Fragment {

    private static final String ARG_PROJECT_ID = "arg_project_id";
    private static final long AUTOSAVE_DELAY_MS = 1000;

    private final Handler handler = new Handler(Looper.getMainLooper());

    private ProjectViewModel viewModel;
    private TextView saveState;
    private long projectId;
    private boolean loaded = false;

    public static ScriptFragment newInstance(long projectId) {
        ScriptFragment fragment = new ScriptFragment();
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
        return inflater.inflate(R.layout.fragment_script, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(requireActivity()).get(ProjectViewModel.class);
        saveState = view.findViewById(R.id.scriptSaveState);
        com.google.android.material.textfield.TextInputEditText editor =
                view.findViewById(R.id.scriptEditor);

        projectId = getArguments() != null ? getArguments().getLong(ARG_PROJECT_ID) : -1;

        // Load the saved notes once, without overwriting them on every DB update.
        viewModel.loadProject(projectId, project -> {
            if (project != null && !loaded) {
                loaded = true;
                editor.setText(project.scriptNotes);
            }
        });

        editor.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                if (!loaded) {
                    return;
                }
                saveState.setText("Saving…");
                handler.removeCallbacks(saveRunnable);
                handler.postDelayed(saveRunnable, AUTOSAVE_DELAY_MS);
            }
        });
    }

    private final Runnable saveRunnable = () -> {
        com.google.android.material.textfield.TextInputEditText editor =
                requireView().findViewById(R.id.scriptEditor);
        String notes = editor.getText() == null ? "" : editor.getText().toString();
        viewModel.saveScriptNotes(projectId, notes);
        saveState.setText("Saved");
    };

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        handler.removeCallbacks(saveRunnable);
    }
}
