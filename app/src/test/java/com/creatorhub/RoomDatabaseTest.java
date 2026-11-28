package com.creatorhub;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import android.content.Context;

import androidx.room.Room;
import androidx.test.core.app.ApplicationProvider;

import com.creatorhub.data.db.AppDatabase;
import com.creatorhub.data.model.Project;
import com.creatorhub.data.model.Shot;
import com.creatorhub.data.model.Status;
import com.creatorhub.repository.ProjectRepository;
import com.creatorhub.repository.RoomProjectRepository;
import com.creatorhub.repository.RoomShotRepository;
import com.creatorhub.repository.ShotRepository;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.util.List;

/**
 * Phase 1 acceptance: insert and read a project from a test, no UI.
 * Runs on an in-memory Room database with Robolectric.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class RoomDatabaseTest {

    private AppDatabase db;
    private ProjectRepository projectRepository;
    private ShotRepository shotRepository;

    @Before
    public void setUp() {
        Context context = ApplicationProvider.getApplicationContext();
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase.class)
                .allowMainThreadQueries()
                .build();
        projectRepository = RoomProjectRepository.create(db);
        shotRepository = RoomShotRepository.create(db);
    }

    @After
    public void tearDown() {
        db.close();
    }

    @Test
    public void insertAndReadProject() {
        Project project = new Project();
        project.title = "Camera test";
        project.platform = "YouTube";
        project.status = Status.IDEA;

        long id = projectRepository.insert(project);
        Project loaded = projectRepository.getById(id);

        assertNotNull(loaded);
        assertEquals("Camera test", loaded.title);
        assertEquals(Status.IDEA, loaded.status);
        assertEquals(1, projectRepository.getAll().size());
    }

    @Test
    public void deletingProjectCascadesToShots() {
        Project project = new Project();
        project.title = "Cascade";
        long projectId = projectRepository.insert(project);

        Shot shot = new Shot();
        shot.projectId = projectId;
        shot.orderIndex = 0;
        shot.description = "Establishing shot";
        shotRepository.insert(shot);
        assertEquals(1, shotRepository.countForProject(projectId));

        projectRepository.delete(projectRepository.getById(projectId));

        List<Project> remaining = projectRepository.getAll();
        assertTrue(remaining.isEmpty());
        assertEquals(0, shotRepository.countForProject(projectId));
    }

    @Test
    public void updateStatusPersists() {
        Project project = new Project();
        project.title = "Status";
        long id = projectRepository.insert(project);

        projectRepository.updateStatus(id, Status.EDIT.ordinal());

        assertEquals(Status.EDIT, projectRepository.getById(id).status);
    }
}
