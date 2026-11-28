package com.creatorhub.repository;

import androidx.lifecycle.LiveData;

import com.creatorhub.data.model.Project;

import java.util.List;

/** Hides the Room database from the UI (Repository pattern). */
public interface ProjectRepository {

    LiveData<List<Project>> observeAll();

    LiveData<Project> observeById(long projectId);

    List<Project> getAll();

    Project getById(long projectId);

    long insert(Project project);

    void update(Project project);

    void delete(Project project);

    void updateStatus(long projectId, int statusOrdinal);

    void saveScriptNotes(long projectId, String notes);

    /** All projects whose deadline is on or before {@code untilEpochMillis}. */
    List<Project> findDueBefore(long untilEpochMillis);
}
