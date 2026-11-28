package com.creatorhub.ui;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.creatorhub.R;

/**
 * Hosts every tab of one project: Script, Shots, Checklist, Assets and
 * Storyboard. The tabs are added in Phases 3 to 7.
 */
public class ProjectDetailActivity extends AppCompatActivity {

    public static final String EXTRA_PROJECT_ID = "extra_project_id";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_project_detail);
        setTitle("Project");
    }
}
