package com.creatorhub.data.db;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.creatorhub.data.model.Asset;

import java.util.List;

@Dao
public interface AssetDao {

    @Insert
    long insert(Asset asset);

    @Update
    void update(Asset asset);

    @Delete
    void delete(Asset asset);

    @Query("SELECT * FROM assets WHERE project_id = :projectId ORDER BY created_at DESC")
    List<Asset> getForProject(long projectId);

    @Query("SELECT * FROM assets WHERE project_id = :projectId ORDER BY created_at DESC")
    LiveData<List<Asset>> getForProjectLive(long projectId);

    @Query("SELECT * FROM assets WHERE id = :id")
    Asset getById(long id);

    @Query("SELECT * FROM assets WHERE project_id = :projectId AND name LIKE '%' || :query || '%' ORDER BY name ASC")
    List<Asset> searchByName(long projectId, String query);

    @Query("SELECT * FROM assets WHERE project_id = :projectId AND folder_id IS NULL")
    List<Asset> getRootAssets(long projectId);

    @Query("DELETE FROM assets WHERE project_id = :projectId")
    void deleteForProject(long projectId);
}
