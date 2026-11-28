package com.creatorhub.ui;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;
import androidx.viewpager2.widget.ViewPager2;

import com.creatorhub.R;
import com.creatorhub.ui.checklist.ChecklistFragment;
import com.creatorhub.ui.script.ScriptFragment;
import com.creatorhub.ui.shots.ShotListFragment;
import com.creatorhub.viewmodel.ProjectViewModel;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

/**
 * One project detail screen with tabs: Script, Shots, Checklist (Phase 4).
 * Assets and Storyboard tabs are added in Phases 5 and 7.
 */
public class ProjectDetailActivity extends AppCompatActivity {

    public static final String EXTRA_PROJECT_ID = "extra_project_id";

    private long projectId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_project_detail);

        projectId = getIntent().getLongExtra(EXTRA_PROJECT_ID, -1);

        ProjectViewModel viewModel = new ViewModelProvider(this).get(ProjectViewModel.class);
        viewModel.loadProject(projectId, project -> {
            if (project != null && !isFinishing()) {
                setTitle(project.title);
                com.google.android.material.textview.MaterialTextView header =
                        findViewById(R.id.projectTitleHeader);
                header.setText(project.title);
            }
        });

        TabLayout tabs = findViewById(R.id.detailTabs);
        ViewPager2 pager = findViewById(R.id.detailPager);
        pager.setAdapter(new DetailPagerAdapter(this));

        new TabLayoutMediator(tabs, pager, (tab, position) ->
                tab.setText(getResources().getStringArray(R.array.detail_tabs)[position])
        ).attach();
    }

    private class DetailPagerAdapter extends FragmentStateAdapter {

        DetailPagerAdapter(@NonNull FragmentActivity activity) {
            super(activity);
        }

        @NonNull
        @Override
        public Fragment createFragment(int position) {
            switch (position) {
                case 0:
                    return ScriptFragment.newInstance(projectId);
                case 1:
                    return ShotListFragment.newInstance(projectId);
                case 2:
                    return ChecklistFragment.newInstance(projectId);
                default:
                    return com.creatorhub.ui.assets.AssetLibraryFragment.newInstance(projectId);
            }
        }

        @Override
        public int getItemCount() {
            return 4;
        }
    }
}
