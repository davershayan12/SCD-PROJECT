package com.creatorhub.ui;

import android.Manifest;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.creatorhub.R;
import com.creatorhub.data.model.Project;
import com.creatorhub.data.model.Status;
import com.creatorhub.util.DateUtils;
import com.creatorhub.util.SettingsUtil;
import com.creatorhub.viewmodel.DashboardViewModel;
import com.creatorhub.viewmodel.ProjectViewModel;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.List;

/**
 * Dashboard + project list (Phases 2 and 8). Counts per stage, upcoming
 * deadlines, and the reminder lead-time setting. Long-press deletes a project.
 */
public class MainActivity extends AppCompatActivity implements ProjectAdapter.Listener {

    private ProjectViewModel viewModel;
    private DashboardViewModel dashboardViewModel;
    private ProjectAdapter adapter;
    private TextView emptyView;
    private TextView dueSoonView;

    private final ActivityResultLauncher<String> requestNotifications =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {
                String message = granted
                        ? "Reminders enabled"
                        : "Reminders off - the dashboard still shows due-soon projects";
                Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        viewModel = new ViewModelProvider(this).get(ProjectViewModel.class);
        dashboardViewModel = new ViewModelProvider(this).get(DashboardViewModel.class);
        adapter = new ProjectAdapter(this);
        emptyView = findViewById(R.id.emptyView);
        dueSoonView = findViewById(R.id.dueSoonView);

        RecyclerView list = findViewById(R.id.projectList);
        list.setLayoutManager(new LinearLayoutManager(this));
        list.setAdapter(adapter);

        findViewById(R.id.fabAddProject).setOnClickListener(v ->
                startActivity(new Intent(this, ProjectEditActivity.class)));
        findViewById(R.id.fabBoard).setOnClickListener(v ->
                startActivity(new Intent(this, StatusBoardActivity.class)));

        ImageButton settings = findViewById(R.id.buttonSettings);
        settings.setOnClickListener(v -> showSettingsDialog());

        viewModel.projects().observe(this, projects -> {
            adapter.submit(projects);
            emptyView.setVisibility(
                    projects == null || projects.isEmpty() ? View.VISIBLE : View.GONE);
        });

        dashboardViewModel.stageCounts().observe(this, counts -> {
            if (counts == null) {
                return;
            }
            ((TextView) findViewById(R.id.countIdea)).setText("IDEA\n" + counts[0]);
            ((TextView) findViewById(R.id.countShoot)).setText("SHOOT\n" + counts[1]);
            ((TextView) findViewById(R.id.countEdit)).setText("EDIT\n" + counts[2]);
            ((TextView) findViewById(R.id.countPublish)).setText("PUBLISH\n" + counts[3]);
        });

        dashboardViewModel.dueSoon().observe(this, due -> showDueSoon(due));

        requestNotificationPermissionIfNeeded();
    }

    private void requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            requestNotifications.launch(Manifest.permission.POST_NOTIFICATIONS);
        }
    }

    private void showDueSoon(List<Project> due) {
        if (due == null || due.isEmpty()) {
            dueSoonView.setVisibility(View.GONE);
            return;
        }
        dueSoonView.setVisibility(View.VISIBLE);
        StringBuilder text = new StringBuilder(getString(R.string.due_soon) + ": ");
        for (Project project : due) {
            int days = DateUtils.daysUntil(project.deadline);
            text.append(project.title)
                    .append(" (").append(days <= 0 ? "today" : days + "d").append(")  ");
        }
        dueSoonView.setText(text.toString());
    }

    private void showSettingsDialog() {
        int current = SettingsUtil.reminderLeadDays(this);
        String[] options = {"1 day before", "2 days before", "3 days before", "7 days before"};
        int[] days = {1, 2, 3, 7};
        int checked = 0;
        for (int i = 0; i < days.length; i++) {
            if (days[i] == current) {
                checked = i;
            }
        }
        new MaterialAlertDialogBuilder(this)
                .setTitle("Reminder lead time")
                .setSingleChoiceItems(options, checked, (dialog, which) -> {
                    SettingsUtil.setReminderLeadDays(this, days[which]);
                    dialog.dismiss();
                    Toast.makeText(this, "Reminder set to " + options[which], Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    @Override
    public void onProjectClicked(Project project) {
        Intent intent = new Intent(this, ProjectDetailActivity.class);
        intent.putExtra(ProjectDetailActivity.EXTRA_PROJECT_ID, project.id);
        startActivity(intent);
    }

    @Override
    public void onProjectLongClicked(Project project) {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Delete " + project.title + "?")
                .setMessage("Shots, checklist and library files of this project are deleted too.")
                .setPositiveButton(R.string.delete, (d, w) -> viewModel.delete(project))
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
