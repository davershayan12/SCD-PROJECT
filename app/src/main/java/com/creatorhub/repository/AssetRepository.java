package com.creatorhub.repository;

import androidx.lifecycle.LiveData;

import com.creatorhub.data.model.Asset;
import com.creatorhub.data.model.Folder;

import java.util.List;

/** Library storage for assets and folders (Composite tree, Phase 5). */
public interface AssetRepository {

    LiveData<List<Asset>> observeForProject(long projectId);

    List<Asset> getForProject(long projectId);

    Asset getById(long assetId);

    long insert(Asset asset);

    void update(Asset asset);

    void delete(Asset asset);

    List<Asset> searchByName(long projectId, String query);

    List<Folder> getFolders(long projectId);

    LiveData<List<Folder>> observeFolders(long projectId);

    List<Folder> getChildren(long projectId, Long parentId);

    Folder getFolder(long folderId);

    long insert(Folder folder);

    void update(Folder folder);

    void deleteFolder(Folder folder);
}
