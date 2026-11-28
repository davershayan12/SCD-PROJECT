package com.creatorhub.ui;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.creatorhub.R;
import com.creatorhub.data.model.Project;
import com.creatorhub.pattern.builder.ProjectBuilder;
import com.creatorhub.util.DateUtils;
import com.creatorhub.viewmodel.ProjectViewModel;
import com.google.android.material.textfield.TextInputEditText;

import java.util.Calendar;

/**
 * Add or edit a project. New projects are built with {@link ProjectBuilder}.
 */
public class ProjectEditActivity extends AppCompatActivity {

    public static final String EXTRA_PROJECT_ID = "extra_project_id";

    private ProjectViewModel viewModel;
    private TextInputEditText titleInput;
    private TextInputEditText platformInput;
    private TextInputEditText deadlineInput;
    private Long deadline;
    private Long editingProjectId;
    private String templateType = "YouTube";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_project_edit);

        viewModel = new ViewModelProvider(this).get(ProjectViewModel.class);
        titleInput = findViewById(R.id.inputTitle);
        platformInput = findViewById(R.id.inputPlatform);
        deadlineInput = findViewById(R.id.inputDeadline);

        deadlineInput.setOnClickListener(v -> pickDate());

        findViewById(R.id.btnTemplateYouTube).setOnClickListener(v -> templateType = "YouTube");
        findViewById(R.id.btnTemplateReels).setOnClickListener(v -> templateType = "Reels");
        findViewById(R.id.btnTemplateShortFilm).setOnClickListener(v -> templateType = "Short film");

        editingProjectId = getIntent().hasExtra(EXTRA_PROJECT_ID)
                ? getIntent().getLongExtra(EXTRA_PROJECT_ID, -1) : null;
        if (editingProjectId != null) {
            findViewById(R.id.buttonDelete).setVisibility(View.VISIBLE);
            findViewById(R.id.templateGroup).setVisibility(View.GONE);
            viewModel.loadProject(editingProjectId, project -> {
                if (project != null && !isFinishing()) {
                    titleInput.setText(project.title);
                    platformInput.setText(project.platform);
                    deadline = project.deadline;
                    deadlineInput.setText(DateUtils.formatDate(deadline));
                }
            });
        }

        findViewById(R.id.buttonSave).setOnClickListener(v -> save());
        findViewById(R.id.buttonDelete).setOnClickListener(v -> {
            viewModel.loadProject(editingProjectId, project -> {
                if (project != null) {
                    viewModel.delete(project);
                }
                finish();
            });
        });
    }

    private void pickDate() {
        Calendar cal = Calendar.getInstance();
        if (deadline != null) {
            cal.setTimeInMillis(deadline);
        }
        new DatePickerDialog(this, (picker, year, month, day) -> {
            Calendar chosen = Calendar.getInstance();
            chosen.set(year, month, day, 23, 59, 59);
            deadline = chosen.getTimeInMillis();
            deadlineInput.setText(DateUtils.formatDate(deadline));
        }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void save() {
        String title = titleInput.getText() == null ? "" : titleInput.getText().toString();
        String platform = platformInput.getText() == null ? "" : platformInput.getText().toString();

        try {
            ProjectBuilder builder = new ProjectBuilder()
                    .title(title)
                    .platform(platform.isEmpty() ? "YouTube" : platform);
            if (deadline != null) {
                builder.deadline(deadline);
            }
            if (editingProjectId != null) {
                viewModel.loadProject(editingProjectId, existing -> {
                    if (existing == null) {
                        return;
                    }
                    existing.title = title;
                    existing.platform = platform;
                    existing.deadline = deadline;
                    existing.touch();
                    viewModel.update(existing);
                    finish();
                });
            } else {
                viewModel.createWithTemplate(builder.build(), templateType);
                Toast.makeText(this, R.string.new_project, Toast.LENGTH_SHORT).show();
                finish();
            }
        } catch (IllegalStateException e) {
            Toast.makeText(this, e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
}
