package com.creatorhub.ui;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.creatorhub.R;
import com.creatorhub.ui.shots.ShotListFragment;

/**
 * Hosts the tabs of one project. Shot list first (Phase 3); Script,
 * Checklist, Assets and Storyboard tabs are added in Phases 4 to 7.
 */
public class ProjectDetailActivity extends AppCompatActivity {

    public static final String EXTRA_PROJECT_ID = "extra_project_id";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_project_detail);
        long projectId = getIntent().getLongExtra(EXTRA_PROJECT_ID, -1);

        if (savedInstanceState == null) {
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.detailContainer, ShotListFragment.newInstance(projectId))
                    .commit();
        }
    }
}
