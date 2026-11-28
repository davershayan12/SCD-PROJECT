package com.creatorhub.repository;

import androidx.lifecycle.LiveData;

import com.creatorhub.data.db.AppDatabase;
import com.creatorhub.data.db.ChecklistItemDao;
import com.creatorhub.data.model.ChecklistItem;

import java.util.List;

/** Room-backed implementation of {@link ChecklistRepository}. */
public class RoomChecklistRepository implements ChecklistRepository {

    private final ChecklistItemDao dao;

    public RoomChecklistRepository(ChecklistItemDao dao) {
        this.dao = dao;
    }

    public static RoomChecklistRepository create(AppDatabase db) {
        return new RoomChecklistRepository(db.checklistItemDao());
    }

    @Override
    public LiveData<List<ChecklistItem>> observeForProject(long projectId) {
        return dao.getForProjectLive(projectId);
    }

    @Override
    public List<ChecklistItem> getForProject(long projectId) {
        return dao.getForProject(projectId);
    }

    @Override
    public void insertAll(List<ChecklistItem> items) {
        dao.insertAll(items);
    }

    @Override
    public void insert(ChecklistItem item) {
        dao.insert(item);
    }

    @Override
    public void update(ChecklistItem item) {
        dao.update(item);
    }

    @Override
    public void delete(ChecklistItem item) {
        dao.delete(item);
    }

    @Override
    public int countTotal(long projectId) {
        return dao.countTotal(projectId);
    }

    @Override
    public int countDone(long projectId) {
        return dao.countDone(projectId);
    }
}
