package com.creatorhub.viewmodel;

import android.app.Application;
import android.content.Context;
import android.net.Uri;

import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.creatorhub.data.model.Asset;
import com.creatorhub.data.model.Folder;
import com.creatorhub.pattern.factory.AssetFactory;
import com.creatorhub.pattern.strategy.FilterStrategy;
import com.creatorhub.pattern.strategy.SortStrategy;
import com.creatorhub.repository.AppRepositories;
import com.creatorhub.repository.AssetRepository;
import com.creatorhub.repository.Repositories;
import com.creatorhub.util.FileUtils;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * Library state for one project: the current folder, the visible assets
 * (after the active {@link FilterStrategy} and {@link SortStrategy}) and the
 * import/copy logic.
 */
public class AssetViewModel extends AndroidViewModel {

    private final AssetRepository repository;
    private final MutableLiveData<List<Asset>> visibleAssets = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<Long> currentFolderId = new MutableLiveData<>(null);

    // Current strategies (Strategy pattern: swapped at runtime).
    private FilterStrategy filterStrategy = new FilterStrategy.NoFilter();
    private SortStrategy sortStrategy = new SortStrategy.ByDate();

    private List<Asset> latest = new ArrayList<>();
    private long projectId = -1;

    public AssetViewModel(Application application) {
        super(application);
        repository = AppRepositories.get(application).assets();
    }

    public LiveData<List<Asset>> visibleAssets() {
        return visibleAssets;
    }

    public LiveData<Long> currentFolderId() {
        return currentFolderId;
    }

    public void loadForProject(long projectId) {
        if (projectId == this.projectId) {
            return; // already observing this project; survives rotation safely
        }
        this.projectId = projectId;
        repository.observeForProject(projectId).observeForever(assets -> {
            latest = assets == null ? new ArrayList<>() : assets;
            applyStrategies();
        });
        repository.observeFolders(projectId).observeForever(folders -> {
            latestFolders = folders == null ? new ArrayList<>() : folders;
            foldersChanged.setValue(latestFolders);
        });
    }

    private List<Folder> latestFolders = new ArrayList<>();
    private final MutableLiveData<List<Folder>> foldersChanged = new MutableLiveData<>();

    public LiveData<List<Folder>> folders() {
        return foldersChanged;
    }

    /** Registers a photo already copied into app storage (camera import). */
    public void importCapturedFile(java.io.File file) {
        if (file == null || !file.exists()) {
            return;
        }
        Repositories.runAsync(() -> {
            Asset asset = AssetFactory.create(projectId, currentFolderId.getValue(),
                    file.getName(), file.getAbsolutePath(), file.length());
            repository.insert(asset);
        });
    }

    private void applyStrategies() {
        Long folderId = currentFolderId.getValue();
        List<Asset> inFolder = new ArrayList<>();
        for (Asset asset : latest) {
            boolean sameFolder = folderId == null
                    ? asset.folderId == null
                    : folderId.equals(asset.folderId);
            if (sameFolder) {
                inFolder.add(asset);
            }
        }
        List<Asset> result = filterStrategy.filter(inFolder);
        visibleAssets.setValue(sortStrategy.sort(result));
    }

    public void setFilter(FilterStrategy strategy) {
        this.filterStrategy = strategy == null ? new FilterStrategy.NoFilter() : strategy;
        applyStrategies();
    }

    public void setSort(SortStrategy strategy) {
        this.sortStrategy = strategy == null ? new SortStrategy.ByDate() : strategy;
        applyStrategies();
    }

    public void openFolder(Long folderId) {
        currentFolderId.setValue(folderId);
        applyStrategies();
    }

    /**
     * Copies the picked file into app storage and registers it in the library.
     * The picker URI is only used for reading, never stored.
     */
    public void importFromUri(Context context, Uri uri) {
        Repositories.runAsync(() -> {
            File copied = FileUtils.copyUriToAppStorage(context, uri, "assets");
            if (copied == null) {
                return;
            }
            Asset asset = AssetFactory.create(projectId, currentFolderId.getValue(),
                    copied.getName(), copied.getAbsolutePath(), copied.length());
            repository.insert(asset);
        });
    }

    public void createFolder(String name) {
        Repositories.runAsync(() -> repository.insert(
                new Folder(projectId, currentFolderId.getValue(), name)));
    }

    public void delete(Asset asset) {
        Repositories.runAsync(() -> {
            FileUtils.deleteQuietly(asset.path);
            repository.delete(asset);
        });
    }

    public void rename(Asset asset, String newName) {
        Repositories.runAsync(() -> {
            asset.name = newName;
            repository.update(asset);
        });
    }

    public void moveToFolder(Asset asset, Long folderId) {
        Repositories.runAsync(() -> {
            asset.folderId = folderId;
            repository.update(asset);
        });
    }

    public void setTag(Asset asset, com.creatorhub.data.model.AssetTag tag) {
        Repositories.runAsync(() -> {
            asset.tag = tag;
            repository.update(asset);
        });
    }

    /** @return true when the asset is attached to at least one shot (simple flag). */
    public void attachToShot(Asset asset, long shotId) {
        Repositories.runAsync(() -> {
            asset.note = (asset.note == null ? "" : asset.note)
                    + (asset.note == null || asset.note.isEmpty() ? "" : "; ")
                    + "attached to shot " + shotId;
            repository.update(asset);
        });
    }

    /** Assets directly inside one folder; call off the main thread. */
    public List<Asset> assetsForFolder(Long folderId) {
        List<Asset> result = new ArrayList<>();
        for (Asset asset : repository.getForProject(projectId)) {
            boolean match = folderId == null
                    ? asset.folderId == null
                    : folderId.equals(asset.folderId);
            if (match) {
                result.add(asset);
            }
        }
        return result;
    }

    public void deleteFolder(Folder folder) {
        Repositories.runAsync(() -> repository.deleteFolder(folder));
    }

    public Asset getById(long assetId) {
        return repository.getById(assetId);
    }
}
