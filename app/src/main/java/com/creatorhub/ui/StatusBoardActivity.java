package com.creatorhub.ui;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.creatorhub.R;
import com.creatorhub.data.model.Project;
import com.creatorhub.data.model.Status;
import com.creatorhub.viewmodel.ProjectViewModel;
import com.google.android.material.tabs.TabLayout;

/**
 * Status board: one tab per pipeline stage. Selecting a tab filters the
 * project list through {@link ProjectViewModel#filterByStatus(Status)}.
 */
public class StatusBoardActivity extends AppCompatActivity implements ProjectAdapter.Listener {

    private static final Status[] STAGES = Status.values();

    private ProjectViewModel viewModel;
    private ProjectAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_status_board);

        setTitle(R.string.status_board);

        viewModel = new ViewModelProvider(this).get(ProjectViewModel.class);
        adapter = new ProjectAdapter(this);

        RecyclerView list = findViewById(R.id.boardList);
        list.setLayoutManager(new LinearLayoutManager(this));
        list.setAdapter(adapter);

        TabLayout tabs = findViewById(R.id.statusTabs);
        for (Status stage : STAGES) {
            tabs.addTab(tabs.newTab().setText(stage.name()));
        }
        tabs.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                viewModel.filterByStatus(STAGES[tab.getPosition()]);
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {
            }

            @Override
            public void onTabReselected(TabLayout.Tab tab) {
            }
        });

        viewModel.projects().observe(this, adapter::submit);
        // Default: show everything until a tab is chosen.
        viewModel.filterByStatus(null);
    }

    @Override
    public void onProjectClicked(Project project) {
        Intent intent = new Intent(this, ProjectDetailActivity.class);
        intent.putExtra(ProjectDetailActivity.EXTRA_PROJECT_ID, project.id);
        startActivity(intent);
    }

    @Override
    public void onProjectLongClicked(Project project) {
        viewModel.delete(project);
    }

    @Override
    public void onMoveNext(Project project) {
        viewModel.moveToNextStage(project);
    }

    @Override
    public void onMoveBack(Project project) {
        viewModel.moveToPreviousStage(project);
    }
}
