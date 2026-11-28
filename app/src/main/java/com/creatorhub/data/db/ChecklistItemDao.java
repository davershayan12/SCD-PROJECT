package com.creatorhub.data.db;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.creatorhub.data.model.ChecklistItem;

import java.util.List;

@Dao
public interface ChecklistItemDao {

    @Insert
    void insertAll(List<ChecklistItem> items);

    @Insert
    long insert(ChecklistItem item);

    @Update
    void update(ChecklistItem item);

    @Delete
    void delete(ChecklistItem item);

    @Query("SELECT * FROM checklist_items WHERE project_id = :projectId ORDER BY order_index ASC, id ASC")
    LiveData<List<ChecklistItem>> getForProjectLive(long projectId);

    @Query("SELECT * FROM checklist_items WHERE project_id = :projectId ORDER BY order_index ASC, id ASC")
    List<ChecklistItem> getForProject(long projectId);

    @Query("SELECT COUNT(*) FROM checklist_items WHERE project_id = :projectId")
    int countTotal(long projectId);

    @Query("SELECT COUNT(*) FROM checklist_items WHERE project_id = :projectId AND done = 1")
    int countDone(long projectId);

    @Query("DELETE FROM checklist_items WHERE project_id = :projectId")
    void deleteForProject(long projectId);
}
