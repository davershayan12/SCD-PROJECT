package com.creatorhub.data.db;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.creatorhub.data.model.Folder;

import java.util.List;

@Dao
public interface FolderDao {

    @Insert
    long insert(Folder folder);

    @Update
    void update(Folder folder);

    @Delete
    void delete(Folder folder);

    @Query("SELECT * FROM folders WHERE project_id = :projectId ORDER BY name ASC")
    List<Folder> getForProject(long projectId);

    @Query("SELECT * FROM folders WHERE project_id = :projectId ORDER BY name ASC")
    LiveData<List<Folder>> getForProjectLive(long projectId);

    @Query("SELECT * FROM folders WHERE project_id = :projectId AND parent_id IS :parentId ORDER BY name ASC")
    List<Folder> getChildren(long projectId, Long parentId);

    @Query("SELECT * FROM folders WHERE id = :id")
    Folder getById(long id);

    @Query("SELECT * FROM folders WHERE project_id = :projectId AND parent_id IS :parentId ORDER BY name ASC")
    LiveData<List<Folder>> getChildrenLive(long projectId, Long parentId);

    @Query("SELECT COUNT(*) FROM folders WHERE project_id = :projectId")
    int countForProject(long projectId);
}
