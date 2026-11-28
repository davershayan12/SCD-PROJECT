package com.creatorhub.repository;

import androidx.lifecycle.LiveData;

import com.creatorhub.data.model.ChecklistItem;

import java.util.List;

public interface ChecklistRepository {

    LiveData<List<ChecklistItem>> observeForProject(long projectId);

    List<ChecklistItem> getForProject(long projectId);

    void insertAll(List<ChecklistItem> items);

    void insert(ChecklistItem item);

    void update(ChecklistItem item);

    void delete(ChecklistItem item);

    int countTotal(long projectId);

    int countDone(long projectId);
}
