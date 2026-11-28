package com.creatorhub.repository;

import androidx.lifecycle.LiveData;

import com.creatorhub.data.db.AppDatabase;
import com.creatorhub.data.db.ShotDao;
import com.creatorhub.data.model.Shot;

import java.util.List;

/** Room-backed implementation of {@link ShotRepository}. */
public class RoomShotRepository implements ShotRepository {

    private final ShotDao dao;

    public RoomShotRepository(ShotDao dao) {
        this.dao = dao;
    }

    public static RoomShotRepository create(AppDatabase db) {
        return new RoomShotRepository(db.shotDao());
    }

    @Override
    public LiveData<List<Shot>> observeForProject(long projectId) {
        return dao.getForProjectLive(projectId);
    }

    @Override
    public List<Shot> getForProject(long projectId) {
        return dao.getForProject(projectId);
    }

    @Override
    public Shot getById(long shotId) {
        return dao.getById(shotId);
    }

    @Override
    public long insert(Shot shot) {
        return dao.insert(shot);
    }

    @Override
    public void insertAll(List<Shot> shots) {
        for (Shot shot : shots) {
            dao.insert(shot);
        }
    }

    @Override
    public void update(Shot shot) {
        dao.update(shot);
    }

    @Override
    public void updateAll(List<Shot> shots) {
        dao.updateAll(shots);
    }

    @Override
    public void delete(Shot shot) {
        dao.delete(shot);
    }

    @Override
    public int countForProject(long projectId) {
        return dao.countForProject(projectId);
    }

    @Override
    public int totalDurationSec(long projectId) {
        return dao.totalDurationSec(projectId);
    }
}
