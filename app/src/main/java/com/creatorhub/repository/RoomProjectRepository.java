package com.creatorhub.repository;

import androidx.lifecycle.LiveData;

import com.creatorhub.data.db.AppDatabase;
import com.creatorhub.data.db.ProjectDao;
import com.creatorhub.data.model.Project;

import java.util.List;

/** Room-backed implementation of {@link ProjectRepository}. */
public class RoomProjectRepository implements ProjectRepository {

    private final ProjectDao dao;

    public RoomProjectRepository(ProjectDao dao) {
        this.dao = dao;
    }

    public static RoomProjectRepository create(AppDatabase db) {
        return new RoomProjectRepository(db.projectDao());
    }

    @Override
    public LiveData<List<Project>> observeAll() {
        return dao.getAllLive();
    }

    @Override
    public LiveData<Project> observeById(long projectId) {
        return dao.getByIdLive(projectId);
    }

    @Override
    public List<Project> getAll() {
        return dao.getAll();
    }

    @Override
    public Project getById(long projectId) {
        return dao.getById(projectId);
    }

    @Override
    public long insert(Project project) {
        return dao.insert(project);
    }

    @Override
    public void update(Project project) {
        dao.update(project);
    }

    @Override
    public void delete(Project project) {
        dao.delete(project);
    }

    @Override
    public void updateStatus(long projectId, int statusOrdinal) {
        dao.updateStatus(projectId, statusOrdinal, System.currentTimeMillis());
    }

    @Override
    public void saveScriptNotes(long projectId, String notes) {
        dao.saveScriptNotes(projectId, notes, System.currentTimeMillis());
    }

    @Override
    public List<Project> findDueBefore(long untilEpochMillis) {
        return dao.dueBetweenStatuses(-1, untilEpochMillis);
    }
}
