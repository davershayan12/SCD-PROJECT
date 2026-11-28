package com.creatorhub.repository;

import androidx.lifecycle.LiveData;

import com.creatorhub.data.model.Shot;

import java.util.List;

public interface ShotRepository {

    LiveData<List<Shot>> observeForProject(long projectId);

    List<Shot> getForProject(long projectId);

    Shot getById(long shotId);

    long insert(Shot shot);

    void insertAll(List<Shot> shots);

    void update(Shot shot);

    void updateAll(List<Shot> shots);

    void delete(Shot shot);

    int countForProject(long projectId);

    int totalDurationSec(long projectId);
}
