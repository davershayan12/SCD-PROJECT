package com.creatorhub.data.db;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.creatorhub.data.model.Project;

import java.util.List;

@Dao
public interface ProjectDao {

    @Insert
    long insert(Project project);

    @Update
    void update(Project project);

    @Delete
    void delete(Project project);

    @Query("SELECT * FROM projects ORDER BY created_at DESC")
    LiveData<List<Project>> getAllLive();

    @Query("SELECT * FROM projects ORDER BY created_at DESC")
    List<Project> getAll();

    @Query("SELECT * FROM projects WHERE id = :id")
    Project getById(long id);

    @Query("SELECT * FROM projects WHERE id = :id")
    LiveData<Project> getByIdLive(long id);

    @Query("SELECT * FROM projects WHERE status = :statusOrdinal AND deadline IS NOT NULL AND deadline <= :until ORDER BY deadline ASC")
    List<Project> dueBetweenStatuses(int statusOrdinal, long until);

    @Query("UPDATE projects SET script_notes = :notes, updated_at = :now WHERE id = :projectId")
    void saveScriptNotes(long projectId, String notes, long now);

    @Query("UPDATE projects SET status = :statusOrdinal, updated_at = :now WHERE id = :projectId")
    void updateStatus(long projectId, int statusOrdinal, long now);

    @Query("DELETE FROM projects")
    void deleteAll();
}
