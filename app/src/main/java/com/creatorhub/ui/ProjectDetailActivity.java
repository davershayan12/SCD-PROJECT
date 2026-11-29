package com.creatorhub.ui;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.viewpager2.adapter.FragmentStateAdapter;
import androidx.viewpager2.widget.ViewPager2;
import androidx.appcompat.widget.Toolbar;

import com.creatorhub.R;
import com.creatorhub.repository.AppRepositories;
import com.creatorhub.repository.ProjectTransferService;
import com.creatorhub.repository.Repositories;
import com.creatorhub.ui.assets.AssetLibraryFragment;
import com.creatorhub.ui.checklist.ChecklistFragment;
import com.creatorhub.ui.script.ScriptFragment;
import com.creatorhub.ui.shots.ShotListFragment;
import com.creatorhub.util.ShareHelper;
import com.creatorhub.util.ZipUtils;
import com.creatorhub.viewmodel.ProjectViewModel;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;

/**
 * One project detail screen with tabs: Script, Shots, Checklist, Assets.
 * The Storyboard tab is added in Phase 7. The toolbar menu carries the
 * Phase 6 export/import actions.
 */
public class ProjectDetailActivity extends AppCompatActivity {

    public static final String EXTRA_PROJECT_ID = "extra_project_id";

    private long projectId;
    private ProjectViewModel viewModel;

    private final ActivityResultLauncher<String> pickZip =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) {
                    importProjectZip(uri);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_project_detail);

        projectId = getIntent().getLongExtra(EXTRA_PROJECT_ID, -1);

        Toolbar toolbar = findViewById(R.id.detailToolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        viewModel = new ViewModelProvider(this).get(ProjectViewModel.class);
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

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_project_detail, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == android.R.id.home) {
            finish();
            return true;
        }
        if (id == R.id.action_export_project) {
            exportProject();
            return true;
        }
        if (id == R.id.action_import_project) {
            pickZip.launch("application/zip");
            return true;
        }
        if (id == R.id.action_edit_project) {
            Intent intent = new Intent(this, ProjectEditActivity.class);
            intent.putExtra(ProjectEditActivity.EXTRA_PROJECT_ID, projectId);
            startActivity(intent);
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    /** ZIP export (project JSON + files), then the user picks a share target. */
    private void exportProject() {
        Repositories.runAsync(() -> {
            try {
                File exportsDir = new File(getFilesDir(), "exports");
                if (!exportsDir.exists()) {
                    exportsDir.mkdirs();
                }
                String safeTitle = ("project_" + projectId).replaceAll("[^A-Za-z0-9_]", "");
                File zip = new File(exportsDir, safeTitle + ".zip");
                new ProjectTransferService(AppRepositories.get(getApplicationContext()))
                        .exportProject(getApplicationContext(), projectId, zip);
                runOnUiThread(() -> ShareHelper.shareSingle(this, zip, getString(R.string.export_project)));
            } catch (Exception e) {
                runOnUiThread(() ->
                        Toast.makeText(this, "Export failed: " + e.getMessage(), Toast.LENGTH_LONG).show());
            }
        });
    }

    /** ZIP import: unzip into a temp dir, then remap and insert everything. */
    private void importProjectZip(Uri uri) {
        Repositories.runAsync(() -> {
            try {
                File tempZip = new File(getCacheDir(), "import_" + System.currentTimeMillis() + ".zip");
                try (InputStream in = getContentResolver().openInputStream(uri);
                     FileOutputStream out = new FileOutputStream(tempZip)) {
                    if (in == null) {
                        throw new IllegalArgumentException("Cannot read the selected file");
                    }
                    byte[] buffer = new byte[8192];
                    int read;
                    while ((read = in.read(buffer)) > 0) {
                        out.write(buffer, 0, read);
                    }
                }
                File snapshotDir = new File(getCacheDir(), "import_" + System.currentTimeMillis());
                ZipUtils.unzip(tempZip, snapshotDir);
                long newId = new ProjectTransferService(AppRepositories.get(getApplicationContext()))
                        .importFromDirectory(getApplicationContext(), snapshotDir);
                tempZip.delete();
                runOnUiThread(() -> Toast.makeText(this,
                        "Project imported (id " + newId + ")", Toast.LENGTH_LONG).show());
            } catch (Exception e) {
                runOnUiThread(() ->
                        Toast.makeText(this, "Import failed: " + e.getMessage(), Toast.LENGTH_LONG).show());
            }
        });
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
                case 3:
                    return AssetLibraryFragment.newInstance(projectId);
                default:
                    return com.creatorhub.ui.storyboard.StoryboardFragment.newInstance(projectId);
            }
        }

        @Override
        public int getItemCount() {
            return 5;
        }
    }
}
