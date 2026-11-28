package com.creatorhub.data.db;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.creatorhub.data.model.Shot;

import java.util.List;

@Dao
public interface ShotDao {

    @Insert
    long insert(Shot shot);

    @Update
    void update(Shot shot);

    @Update
    void updateAll(List<Shot> shots);

    @Delete
    void delete(Shot shot);

    @Query("SELECT * FROM shots WHERE project_id = :projectId ORDER BY order_index ASC")
    List<Shot> getForProject(long projectId);

    @Query("SELECT * FROM shots WHERE project_id = :projectId ORDER BY order_index ASC")
    LiveData<List<Shot>> getForProjectLive(long projectId);

    @Query("SELECT * FROM shots WHERE id = :id")
    Shot getById(long id);

    @Query("SELECT COUNT(*) FROM shots WHERE project_id = :projectId")
    int countForProject(long projectId);

    @Query("SELECT COALESCE(SUM(duration_sec), 0) FROM shots WHERE project_id = :projectId")
    int totalDurationSec(long projectId);

    @Query("DELETE FROM shots WHERE project_id = :projectId")
    void deleteForProject(long projectId);
}
