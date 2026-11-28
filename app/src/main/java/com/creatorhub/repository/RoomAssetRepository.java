package com.creatorhub.repository;

import androidx.lifecycle.LiveData;

import com.creatorhub.data.db.AppDatabase;
import com.creatorhub.data.db.AssetDao;
import com.creatorhub.data.db.FolderDao;
import com.creatorhub.data.model.Asset;
import com.creatorhub.data.model.Folder;

import java.util.List;

/** Room-backed implementation of {@link AssetRepository}. */
public class RoomAssetRepository implements AssetRepository {

    private final AssetDao assetDao;
    private final FolderDao folderDao;

    public RoomAssetRepository(AssetDao assetDao, FolderDao folderDao) {
        this.assetDao = assetDao;
        this.folderDao = folderDao;
    }

    public static RoomAssetRepository create(AppDatabase db) {
        return new RoomAssetRepository(db.assetDao(), db.folderDao());
    }

    @Override
    public LiveData<List<Asset>> observeForProject(long projectId) {
        return assetDao.getForProjectLive(projectId);
    }

    @Override
    public List<Asset> getForProject(long projectId) {
        return assetDao.getForProject(projectId);
    }

    @Override
    public Asset getById(long assetId) {
        return assetDao.getById(assetId);
    }

    @Override
    public long insert(Asset asset) {
        return assetDao.insert(asset);
    }

    @Override
    public void update(Asset asset) {
        assetDao.update(asset);
    }

    @Override
    public void delete(Asset asset) {
        assetDao.delete(asset);
    }

    @Override
    public List<Asset> searchByName(long projectId, String query) {
        return assetDao.searchByName(projectId, query);
    }

    @Override
    public List<Folder> getFolders(long projectId) {
        return folderDao.getForProject(projectId);
    }

    @Override
    public LiveData<List<Folder>> observeFolders(long projectId) {
        return folderDao.getForProjectLive(projectId);
    }

    @Override
    public List<Folder> getChildren(long projectId, Long parentId) {
        return folderDao.getChildren(projectId, parentId);
    }

    @Override
    public Folder getFolder(long folderId) {
        return folderDao.getById(folderId);
    }

    @Override
    public long insert(Folder folder) {
        return folderDao.insert(folder);
    }

    @Override
    public void update(Folder folder) {
        folderDao.update(folder);
    }

    @Override
    public void deleteFolder(Folder folder) {
        folderDao.delete(folder);
    }
}
