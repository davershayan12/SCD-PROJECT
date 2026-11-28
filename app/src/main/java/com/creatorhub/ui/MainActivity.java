package com.creatorhub.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.creatorhub.R;
import com.creatorhub.data.model.Project;
import com.creatorhub.viewmodel.ProjectViewModel;

/**
 * Project list screen. Long-press deletes a project.
 */
public class MainActivity extends AppCompatActivity implements ProjectAdapter.Listener {

    private ProjectViewModel viewModel;
    private ProjectAdapter adapter;
    private TextView emptyView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        viewModel = new ViewModelProvider(this).get(ProjectViewModel.class);
        adapter = new ProjectAdapter(this);
        emptyView = findViewById(R.id.emptyView);

        RecyclerView list = findViewById(R.id.projectList);
        list.setLayoutManager(new LinearLayoutManager(this));
        list.setAdapter(adapter);

        findViewById(R.id.fabAddProject).setOnClickListener(v ->
                startActivity(new Intent(this, ProjectEditActivity.class)));
        findViewById(R.id.fabBoard).setOnClickListener(v ->
                startActivity(new Intent(this, StatusBoardActivity.class)));

        viewModel.projects().observe(this, projects -> {
            adapter.submit(projects);
            emptyView.setVisibility(
                    projects == null || projects.isEmpty() ? View.VISIBLE : View.GONE);
        });
    }

    @Override
    public void onProjectClicked(Project project) {
        Intent intent = new Intent(this, ProjectDetailActivity.class);
        intent.putExtra(ProjectDetailActivity.EXTRA_PROJECT_ID, project.id);
        startActivity(intent);
    }

    @Override
    public void onProjectLongClicked(Project project) {
        new com.google.android.material.dialog.MaterialAlertDialogBuilder(this)
                .setTitle(project.title)
                .setMessage(getString(R.string.delete))
                .setPositiveButton(android.R.string.ok, (d, w) -> viewModel.delete(project))
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    @Override
    public void onMoveNext(Project project) {
        viewModel.moveToNextStage(project);
        Toast.makeText(this, project.title + " → " + project.status.next(), Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onMoveBack(Project project) {
        viewModel.moveToPreviousStage(project);
    }
}
