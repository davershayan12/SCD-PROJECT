package com.creatorhub.viewmodel;

import android.app.Application;

import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.creatorhub.data.model.ChecklistCategory;
import com.creatorhub.data.model.ChecklistItem;
import com.creatorhub.repository.AppRepositories;
import com.creatorhub.repository.ChecklistRepository;
import com.creatorhub.repository.Repositories;

import java.util.List;

/** Checklist state and progress for one project (Phase 4). */
public class ChecklistViewModel extends AndroidViewModel {

    private final ChecklistRepository repository;
    private final MutableLiveData<List<ChecklistItem>> items = new MutableLiveData<>();
    private final MutableLiveData<int[]> progress = new MutableLiveData<>();

    public ChecklistViewModel(Application application) {
        super(application);
        repository = AppRepositories.get(application).checklist();
    }

    public LiveData<List<ChecklistItem>> items() {
        return items;
    }

    /** int[]{done, total} for the "4 of 9 done" label. */
    public LiveData<int[]> progress() {
        return progress;
    }

    private long loadedProjectId = -1;

    public void loadForProject(long projectId) {
        if (projectId == loadedProjectId) {
            return; // already observing this project; survives rotation safely
        }
        loadedProjectId = projectId;
        repository.observeForProject(projectId).observeForever(list -> {
            items.setValue(list);
            int done = 0;
            if (list != null) {
                for (ChecklistItem item : list) {
                    if (item.done) {
                        done++;
                    }
                }
            }
            progress.setValue(new int[]{done, list == null ? 0 : list.size()});
        });
    }

    public void toggle(ChecklistItem item) {
        item.done = !item.done;
        Repositories.runAsync(() -> repository.update(item));
    }

    public void add(ChecklistCategory category, String label, long projectId) {
        Repositories.runAsync(() -> {
            ChecklistItem item = new ChecklistItem(category, label);
            item.projectId = projectId;
            item.orderIndex = repository.countTotal(projectId);
            repository.insert(item);
        });
    }

    public void delete(ChecklistItem item) {
        Repositories.runAsync(() -> repository.delete(item));
    }
}
