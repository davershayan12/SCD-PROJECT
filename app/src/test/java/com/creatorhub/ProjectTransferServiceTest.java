package com.creatorhub;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import android.content.Context;

import androidx.room.Room;
import androidx.test.core.app.ApplicationProvider;

import com.creatorhub.data.db.AppDatabase;
import com.creatorhub.data.model.Asset;
import com.creatorhub.data.model.ChecklistItem;
import com.creatorhub.data.model.Folder;
import com.creatorhub.data.model.Project;
import com.creatorhub.data.model.Shot;
import com.creatorhub.pattern.builder.ShotListBuilder;
import com.creatorhub.repository.AppRepositories;
import com.creatorhub.repository.ProjectTransferService;
import com.creatorhub.util.ZipUtils;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.io.File;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Phase 6 acceptance: export a project on one "phone" and import it on
 * another - ids are remapped, files are copied into app storage.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class ProjectTransferServiceTest {

    private AppDatabase db;
    private AppRepositories repos;
    private Context context;

    @Before
    public void setUp() {
        context = ApplicationProvider.getApplicationContext();
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase.class)
                .allowMainThreadQueries()
                .build();
        // Robolectric instantiates a second AppDatabase per application object;
        // point the repository container at our in-memory instance.
        AppRepositories.setInstance(db);
        repos = AppRepositories.get(context);
    }

    @After
    public void tearDown() {
        db.close();
        AppRepositories.reset();
    }

    @Test
    public void exportThenImportRecreatesProjectWithNewIds() throws Exception {
        // Build a source project with shots, checklist, folder tree and assets.
        Project project = new Project();
        project.title = "Transfer me";
        project.platform = "YouTube";
        long projectId = repos.projects().insert(project);

        Shot shot = new ShotListBuilder(projectId).addShot("Establishing shot").build().get(0);
        repos.shots().insert(shot);

        ChecklistItem item = new ChecklistItem(com.creatorhub.data.model.ChecklistCategory.MUSIC, "Intro music");
        item.projectId = projectId;
        repos.checklist().insert(item);

        Folder folder = new Folder(projectId, null, "Footage");
        long folderId = repos.assets().insert(folder);
        File assetFile = new File(context.getFilesDir(), "assets/clip.txt");
        assetFile.getParentFile().mkdirs();
        try (FileOutputStream out = new FileOutputStream(assetFile)) {
            out.write("hello".getBytes(StandardCharsets.UTF_8));
        }
        Asset asset = com.creatorhub.pattern.factory.AssetFactory.create(
                projectId, folderId, "clip.txt", assetFile.getAbsolutePath(), assetFile.length());
        repos.assets().insert(asset);

        // Export.
        File zip = new File(context.getCacheDir(), "export.zip");
        ProjectTransferService transfer = new ProjectTransferService(repos);
        File exported = transfer.exportProject(context, projectId, zip);
        assertNotNull(exported);
        assertTrue(exported.length() > 0);

        // Simulate the second device: fresh in-memory state.
        db.close();
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase.class)
                .allowMainThreadQueries()
                .build();
        AppRepositories.setInstance(db);
        repos = AppRepositories.get(context);

        // Unzip like the app does during import.
        File snapshotDir = new File(context.getCacheDir(), "snapshot");
        ZipUtils.unzip(exported, snapshotDir);
        long importedId = new ProjectTransferService(repos).importFromDirectory(context, snapshotDir);

        Project imported = repos.projects().getById(importedId);
        assertEquals("Transfer me", imported.title);

        List<Shot> importedShots = repos.shots().getForProject(importedId);
        assertEquals(1, importedShots.size());
        assertEquals("Establishing shot", importedShots.get(0).description);

        List<ChecklistItem> importedChecklist = repos.checklist().getForProject(importedId);
        assertEquals(1, importedChecklist.size());

        List<Asset> importedAssets = repos.assets().getForProject(importedId);
        assertEquals(1, importedAssets.size());
        assertTrue(new File(importedAssets.get(0).path).exists());
        assertEquals(folderId != 0, importedAssets.get(0).folderId != null);
    }
}
